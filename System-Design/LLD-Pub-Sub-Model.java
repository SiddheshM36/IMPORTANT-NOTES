
import java.time.Instant;
import java.util.*;
import java.util.concurrent.*;

public class Demo {

    // ========================================
    // 1. MESSAGE
    // ========================================

    static class Message {
        private final String messageId;
        private final String payload;
        private final Instant timestamp;

        public Message(String payload) {
            this.messageId = UUID.randomUUID().toString();
            this.payload = payload;
            this.timestamp = Instant.now();
        }

        public String getMessageId() {
            return messageId;
        }

        public String getPayload() {
            return payload;
        }

        public Instant getTimestamp() {
            return timestamp;
        }
    }


    // ========================================
    // 2. TOPIC
    // ========================================

    static class Topic {
        private final String name;

        public Topic(String name) {
            this.name = Objects.requireNonNull(name);
        }

        public String getName() {
            return name;
        }
    }


    // ========================================
    // 3. SUBSCRIBER INTERFACE
    // ========================================

    interface Subscriber {
        void onMessage(Message message);
    }


    // ========================================
    // 4. EMAIL SUBSCRIBER
    // ========================================

    static class EmailSubscriber implements Subscriber {
        @Override
        public void onMessage(Message message) {

            System.out.println(
                    "Email received: " + message.getPayload()
            );
        }
    }


    // ========================================
    // 5. SMS SUBSCRIBER
    // ========================================

    static class SmsSubscriber implements Subscriber {

        @Override
        public void onMessage(Message message) {

            System.out.println(
                    "SMS received: " + message.getPayload()
            );
        }
    }


    // ========================================
    // 6. WHATSAPP SUBSCRIBER
    // ========================================

    static class WhatsAppSubscriber implements Subscriber {

        @Override
        public void onMessage(Message message) {

            System.out.println(
                    "WhatsApp received: " + message.getPayload()
            );
        }
    }


    // ========================================
    // 7. MESSAGE BROKER
    // ========================================

    static class MessageBroker {

        // Topic Name -> List of Subscribers

        private final Map<String, List<Subscriber>>
                subscriptions = new ConcurrentHashMap<>();


        // Subscribe

        public void subscribe(Topic topic, Subscriber subscriber) {

            subscriptions
                    .computeIfAbsent(
                            topic.getName(),
                            key -> new CopyOnWriteArrayList<>()
                    )
                    .add(subscriber);

            System.out.println(
                    "Subscriber added to topic: "
                            + topic.getName()
            );
        }


        // Unsubscribe

        public void unsubscribe(
                Topic topic,
                Subscriber subscriber) {

            List<Subscriber> subscribers =
                    subscriptions.get(topic.getName());

            if (subscribers == null) {
                return;
            }

            subscribers.remove(subscriber);

            System.out.println(
                    "Subscriber removed from topic: "
                            + topic.getName()
            );
        }


        // Publish  //subscriber ke andar ka onMessage call karega bass
        public void publish(Topic topic, Message message) {
            List<Subscriber> subscribers = subscriptions.get(topic.getName());
            if (subscribers == null || subscribers.isEmpty()) {
                System.out.println("No subscribers found for topic: " + topic.getName());
                return;
            }
            System.out.println("\nBroker publishing: " + message.getPayload());
            for (Subscriber subscriber : subscribers) {
                try {
                    subscriber.onMessage(message);
                } catch (Exception e) {
                    System.out.println("Subscriber delivery failed: " + e.getMessage()
                    );
                }
            }
        }
    }


    // ========================================
    // 8. PUBLISHER
    // ========================================

    static class Publisher {
        private final MessageBroker broker;
        public Publisher(MessageBroker broker) {
            this.broker = broker;
        }

        public void publish(Topic topic, String payload) {
            Message message = new Message(payload);
            broker.publish(topic, message);
        }
    }


    // ========================================
    // 9. MAIN
    // ========================================

    public static void main(String[] args) {

        // Create Broker
        MessageBroker broker = new MessageBroker();

        // Create Topics
        Topic orderTopic = new Topic("ORDER_CREATED");
        Topic paymentTopic = new Topic("PAYMENT_SUCCESS");

        // Create Subscribers
        Subscriber email = new EmailSubscriber();
        Subscriber sms = new SmsSubscriber();
        Subscriber whatsapp = new WhatsAppSubscriber();

        // Subscribe to ORDER_CREATED
        broker.subscribe(orderTopic, email);
        broker.subscribe(orderTopic, sms);
        broker.subscribe(orderTopic, whatsapp);


        // Subscribe to PAYMENT_SUCCESS
        broker.subscribe(paymentTopic, email);

        // Create Publisher
        Publisher publisher = new Publisher(broker);

        // Publish Order Message
        publisher.publish(orderTopic, "Order 101 Created");

        // Publish Payment Message
        publisher.publish(paymentTopic, "Payment Successful");

        // Unsubscribe SMS
        broker.unsubscribe(orderTopic, sms);

        // Publish Again
        publisher.publish(orderTopic, "Order 102 Created"
        );
    }
}
