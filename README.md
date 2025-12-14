A/B Testing Platform using Java and MongoDB
📌 Project Description

This project is a simple A/B Testing Platform implemented using Java and MongoDB.
It demonstrates how two variants (A and B) of a feature can be tested and compared based on stored data.
MongoDB is used as the backend database to store experiment information and results.

🛠 Prerequisites

Before running this project, ensure you have the following installed:
Java JDK 8 or above
MongoDB Server (running locally)
Any Java IDE (IntelliJ / Eclipse / VS Code) or Command Prompt

MongoDB Java Driver JAR files:
bson-5.2.0.jar
mongodb-driver-core-5.2.0.jar
mongodb-driver-sync-5.2.0.jar

⚙️ Setup Instructions
Clone or download the project repository.
Place all .java files in a single project folder.
Create a folder named lib and add all MongoDB JAR files into it.

Ensure MongoDB server is running:
mongod
Verify the MongoDB connection string in MongoDBConnection.java.

📂 Compilation Path

If you are compiling from the command line, navigate to the project directory and use:
javac -cp ".;lib/*" MongoDBConnection.java ABTestingPlatformMongo.java MainMongo.java


🔹 On Linux / macOS, replace ; with :
javac -cp ".:lib/*" MongoDBConnection.java ABTestingPlatformMongo.java MainMongo.java

▶️ Execution Path

After successful compilation, run the program using:
java -cp ".;lib/*" MainMongo
🔹 On Linux / macOS:
java -cp ".:lib/*" MainMongo

✨ Features

Java-based A/B testing implementation
MongoDB integration for data storage
Simple experiment creation and result comparison
Modular code structure
Beginner-friendly and easy to extend
Suitable for academic and mini-project use

📊 Output

Displays successful MongoDB connection
Shows experiment data for Variant A and Variant B
Prints comparison results in the console

📌 Conclusion
This project provides a basic understanding of A/B testing concepts and Java–MongoDB integration.
It is ideal for students learning backend development and database-driven applications.
