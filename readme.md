# Bugémon

## How to Build and Run

### Build the project
To clean and compile the project, run :
```bash
mvn clean compile
```

### Run the project (Development)
To run the application using Maven :
```bash
mvn javafx:run
```

### Build the JAR
To package the application into an executable JAR file :
```bash
mvn package
```
The JAR file will be generated in the `target/` directory.

### Run the JAR
To run the JAR file, use the following command:
```bash
java --enable-native-access=ALL-UNNAMED --sun-misc-unsafe-memory-access=allow -jar path/to/jarFile