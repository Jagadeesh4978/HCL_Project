import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

import java.util.*;

public class ABTestingPlatformMongo {
    private final MongoDatabase database;
    private final Random random = new Random();
    private final Scanner scanner = new Scanner(System.in);

    public ABTestingPlatformMongo() {
        this.database = MongoDBConnection.getDatabase();
    }

    //  1. Add Feature
    public void addFeature() {
        System.out.println("\n--- Add New Feature ---");
        System.out.print("Enter Feature ID: ");
        int id = scanner.nextInt();
        scanner.nextLine(); // consume newline
        System.out.print("Enter Feature Name: ");
        String name = scanner.nextLine();
        System.out.print("Enter Feature Description: ");
        String desc = scanner.nextLine();

        MongoCollection<Document> collection = database.getCollection("features");

        // Check if feature already exists
        if (collection.find(new Document("id", id)).first() != null) {
            System.out.println(" Feature with this ID already exists!\n");
            return;
        }

        Document doc = new Document("id", id)
                .append("name", name)
                .append("description", desc);
        collection.insertOne(doc);

        System.out.println("✅ Feature added successfully.\n");
    }

    //  2. Add User Group
    public void addUserGroup() {
        System.out.println("\n--- Add New User Group ---");
        System.out.print("Enter Group ID: ");
        int id = scanner.nextInt();

        System.out.print("Enter number of users in this group: ");
        int count = scanner.nextInt();

        List<Integer> users = new ArrayList<>();
        System.out.println("Enter " + count + " user IDs:");
        for (int i = 0; i < count; i++) {
            System.out.print("User " + (i + 1) + ": ");
            users.add(scanner.nextInt());
        }

        MongoCollection<Document> collection = database.getCollection("user_groups");

        // Check duplicate group ID
        if (collection.find(new Document("id", id)).first() != null) {
            System.out.println("️ Group with this ID already exists!\n");
            return;
        }

        Document doc = new Document("id", id).append("users", users);
        collection.insertOne(doc);

        System.out.println("✅ User group added successfully.\n");
    }

    //  3. Create and Run Test
    public void createAndRunTest() {
        System.out.println("\n--- Create and Run A/B Test ---");
        System.out.print("Enter Test ID: ");
        int testId = scanner.nextInt();
        System.out.print("Enter Feature ID: ");
        int featureId = scanner.nextInt();
        System.out.print("Enter Group ID: ");
        int groupId = scanner.nextInt();

        MongoCollection<Document> testCollection = database.getCollection("tests");

        if (testCollection.find(new Document("testId", testId)).first() != null) {
            System.out.println(" Test with this ID already exists!\n");
            return;
        }

        Document groupDoc = database.getCollection("user_groups")
                .find(new Document("id", groupId))
                .first();

        if (groupDoc == null) {
            System.out.println(" User Group ID not found!\n");
            return;
        }

        List<Integer> users = groupDoc.getList("users", Integer.class);
        Document results = new Document();

        for (Integer user : users) {
            String variant = random.nextBoolean() ? "A" : "B";
            boolean outcome = random.nextBoolean();
            results.append(String.valueOf(user),
                    new Document("variant", variant).append("outcome", outcome));
        }

        Document testDoc = new Document("testId", testId)
                .append("featureId", featureId)
                .append("groupId", groupId)
                .append("results", results);

        testCollection.insertOne(testDoc);
        System.out.println("✅ Test created and executed successfully.\n");
    }

    //  4. Generate Report
    public void generateReport() {
        System.out.println("\n--- Generate A/B Test Report ---");
        System.out.print("Enter Test ID: ");
        int testId = scanner.nextInt();

        MongoCollection<Document> testCollection = database.getCollection("tests");
        Document testDoc = testCollection.find(new Document("testId", testId)).first();

        if (testDoc == null) {
            System.out.println("Test ID not found!\n");
            return;
        }

        Document results = (Document) testDoc.get("results");
        int aTotal = 0, aSuccess = 0, bTotal = 0, bSuccess = 0;

        for (String key : results.keySet()) {
            Document r = (Document) results.get(key);
            String variant = r.getString("variant");
            boolean outcome = r.getBoolean("outcome");

            if (variant.equals("A")) {
                aTotal++;
                if (outcome) aSuccess++;
            } else {
                bTotal++;
                if (outcome) bSuccess++;
            }
        }

        System.out.println("\n===== A/B Test Report =====");
        System.out.println("Test ID: " + testId);
        System.out.println("Feature ID: " + testDoc.getInteger("featureId"));
        System.out.println("Group ID: " + testDoc.getInteger("groupId"));
        System.out.println("-------------------------------");
        System.out.println("Variant A: " + aSuccess + "/" + aTotal +
                " (" + (aTotal > 0 ? (aSuccess * 100.0 / aTotal) : 0) + "%)");
        System.out.println("Variant B: " + bSuccess + "/" + bTotal +
                " (" + (bTotal > 0 ? (bSuccess * 100.0 / bTotal) : 0) + "%)");
        System.out.println("===============================\n");
    }

    //  5. View All Features
    public void viewFeatures() {
        System.out.println("\n--- View All Features ---");
        MongoCollection<Document> collection = database.getCollection("features");
        try (MongoCursor<Document> cursor = collection.find().iterator()) {
            if (!cursor.hasNext()) {
                System.out.println("No features found.\n");
                return;
            }
            while (cursor.hasNext()) {
                Document doc = cursor.next();
                System.out.println("Feature ID: " + doc.getInteger("id"));
                System.out.println("Name: " + doc.getString("name"));
                System.out.println("Description: " + doc.getString("description"));
                System.out.println("----------------------------------");
            }
        }
        System.out.println();
    }

    //  6. View All User Groups
    public void viewUserGroups() {
        System.out.println("\n--- View All User Groups ---");
        MongoCollection<Document> collection = database.getCollection("user_groups");
        try (MongoCursor<Document> cursor = collection.find().iterator()) {
            if (!cursor.hasNext()) {
                System.out.println("No user groups found.\n");
                return;
            }
            while (cursor.hasNext()) {
                Document doc = cursor.next();
                System.out.println("Group ID: " + doc.getInteger("id"));
                System.out.println("Users: " + doc.getList("users", Integer.class));
                System.out.println("----------------------------------");
            }
        }
        System.out.println();
    }

    //  7. View All Tests
    public void viewTests() {
        System.out.println("\n--- View All Tests ---");
        MongoCollection<Document> collection = database.getCollection("tests");
        try (MongoCursor<Document> cursor = collection.find().iterator()) {
            if (!cursor.hasNext()) {
                System.out.println("No tests found.\n");
                return;
            }
            while (cursor.hasNext()) {
                Document doc = cursor.next();
                System.out.println("Test ID: " + doc.getInteger("testId"));
                System.out.println("Feature ID: " + doc.getInteger("featureId"));
                System.out.println("Group ID: " + doc.getInteger("groupId"));
                System.out.println("----------------------------------");
            }
        }
        System.out.println();
    }

    //  8. Menu
    public void showMenu() {
        while (true) {
            System.out.println("==============================================");
            System.out.println("         A/B TESTING PLATFORM MENU         ");
            System.out.println("==============================================");
            System.out.println("1.  Add New Feature");
            System.out.println("2.  Add New User Group");
            System.out.println("3  Create and Run A/B Test");
            System.out.println("4  Generate A/B Test Report");
            System.out.println("5  View All Features");
            System.out.println("6  View All User Groups");
            System.out.println("7  View All Tests");
            System.out.println("8  Exit Program");
            System.out.println("==============================================");
            System.out.print("Enter your choice (1–8): ");

            int choice = scanner.nextInt();
            System.out.println();

            switch (choice) {
                case 1 -> addFeature();
                case 2 -> addUserGroup();
                case 3 -> createAndRunTest();
                case 4 -> generateReport();
                case 5 -> viewFeatures();
                case 6 -> viewUserGroups();
                case 7 -> viewTests();
                case 8 -> {
                    System.out.println("👋 Exiting... Have a great day!");
                    return;
                }
                default -> System.out.println("❌ Invalid choice. Please try again.\n");
            }
        }
    }
}
