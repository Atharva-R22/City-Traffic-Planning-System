# Kafka Setup Guide for Smart City Traffic Platform

## Quick Setup Instructions

### 1. Download and Install Kafka
```bash
# Download Kafka (includes Zookeeper)
# Visit: https://kafka.apache.org/downloads
# Download the binary version (e.g., kafka_2.13-3.6.0.tgz)

# Extract to a folder like C:\kafka
```

### 2. Start Zookeeper (Required for Kafka)
```bash
# Open Command Prompt in Kafka directory
cd C:\kafka

# Start Zookeeper
bin\windows\zookeeper-server-start.bat config\zookeeper.properties
```

### 3. Start Kafka Broker
```bash
# Open NEW Command Prompt (keep Zookeeper running)
cd C:\kafka

# Start Kafka
bin\windows\kafka-server-start.bat config\server.properties
```

### 4. Create Traffic Alerts Topic
```bash
# Open ANOTHER Command Prompt
cd C:\kafka

# Create the topic for traffic alerts
bin\windows\kafka-topics.bat --create --topic traffic-alerts --bootstrap-server localhost:9092 --partitions 1 --replication-factor 1
```

### 5. Verify Topic Creation
```bash
# List all topics
bin\windows\kafka-topics.bat --list --bootstrap-server localhost:9092
```

### 6. Test Kafka (Optional)
```bash
# Start a consumer to see messages
bin\windows\kafka-console-consumer.bat --topic traffic-alerts --from-beginning --bootstrap-server localhost:9092
```

## Running the Application

1. **Make sure MySQL is running** and database `traffic_db` exists
2. **Start Zookeeper** (Step 2 above)
3. **Start Kafka** (Step 3 above)
4. **Run the Spring Boot application**
5. **Check the console** for:
   - Traffic data generation every 5 seconds
   - Kafka alerts when congestion is detected
   - Consumer processing of alerts

## What You'll See

### Normal Operation:
```
Generated Traffic Data: Downtown Intersection - Status: NORMAL (25 vehicles/min)
```

### When Congestion Detected:
```
Generated Traffic Data: Highway 1 Exit - Status: CONGESTION (125 vehicles/min)
🚨 Traffic Alert Sent: Highway 1 Exit - CONGESTION (125 vehicles)
📥 Received Traffic Alert: {"timestamp":"2026-05-02T19:30:15","location":"Highway 1 Exit","status":"CONGESTION",...}
🚨 HIGH PRIORITY: Traffic congestion detected!
🚦 Action: Suggesting traffic light adjustment...
📱 Action: Notifying traffic control room...
🚌 Action: Alerting public transport dispatch...
✅ Alert processed successfully
```

## Troubleshooting

### Kafka Connection Issues:
- Ensure Kafka is running on localhost:9092
- Check if Windows Firewall is blocking the connection
- Verify the topic exists: `bin\windows\kafka-topics.bat --list --bootstrap-server localhost:9092`

### MySQL Connection Issues:
- Ensure MySQL service is running
- Verify database `traffic_db` exists
- Check username/password in application.properties

### Port Conflicts:
- Kafka uses port 9092
- Spring Boot runs on port 8082
- MySQL uses port 3306

## Next Steps (Day 5-10)

Once Kafka is working, the system will:
1. **Day 5**: Enhanced alert logic with multiple alert levels
2. **Day 6-7**: React frontend setup
3. **Day 8**: Map visualization with traffic points
4. **Day 9**: Analytics dashboard
5. **Day 10**: Final polish and documentation
