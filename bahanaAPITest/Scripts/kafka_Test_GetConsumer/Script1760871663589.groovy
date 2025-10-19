import com.kms.katalon.core.testcase.TestCase
import com.kms.katalon.core.testdata.TestData
import com.kms.katalon.core.testobject.TestObject
import com.kms.katalon.core.webservice.keyword.WSBuiltInKeywords as WS
import groovy.json.JsonSlurper
import org.apache.kafka.clients.consumer.KafkaConsumer
import org.apache.kafka.clients.producer.KafkaProducer
import org.apache.kafka.clients.producer.ProducerRecord
import java.time.Duration

// Mock Producer untuk testing
def setupProducer() {
    Properties props = new Properties()
    props.put("bootstrap.servers", "localhost:9092")
    props.put("key.serializer", "org.apache.kafka.common.serialization.StringSerializer")
    props.put("value.serializer", "org.apache.kafka.common.serialization.StringSerializer")
    return new KafkaProducer<>(props)
}

// Consumer setup
def setupConsumer() {
    Properties props = new Properties()
    props.put("bootstrap.servers", "localhost:9092")
    props.put("group.id", "test-group")
    props.put("key.deserializer", "org.apache.kafka.common.serialization.StringDeserializer")
    props.put("value.deserializer", "org.apache.kafka.common.serialization.StringDeserializer")
    return new KafkaConsumer<>(props)
}

// Test case
def producer = setupProducer()
def consumer = setupConsumer()

// Topic untuk testing
def topic = "test-topic"

// Subscribe ke topic
consumer.subscribe([topic])

// Kirim message untuk testing
def testMessage = """
{
    "id": 1,
    "message": "Test Message",
    "timestamp": "${new Date().time}"
}
"""

producer.send(new ProducerRecord<>(topic, testMessage))

// Consume message
def records = consumer.poll(Duration.ofMillis(1000))
assert !records.empty : "No messages received"

// Verify message
records.each { record ->
    println "Received message: ${record.value()}"
    def message = new JsonSlurper().parseText(record.value())
    assert message.id == 1
    assert message.message == "Test Message"
}

// Cleanup
producer.close()
consumer.close()