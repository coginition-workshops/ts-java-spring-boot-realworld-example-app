package com.example.employeemanagement.repository;

import com.example.employeemanagement.model.Employee;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class EmployeeRepository {

    private static final Logger logger = LoggerFactory.getLogger(EmployeeRepository.class);

    private final DynamoDbEnhancedClient dynamoDbEnhancedClient;
    private final DynamoDbClient dynamoDbClient;
    private final String tableName;
    private DynamoDbTable<Employee> employeeTable;

    public EmployeeRepository(DynamoDbEnhancedClient dynamoDbEnhancedClient,
                              DynamoDbClient dynamoDbClient,
                              @Value("${aws.dynamodb.table-name}") String tableName) {
        this.dynamoDbEnhancedClient = dynamoDbEnhancedClient;
        this.dynamoDbClient = dynamoDbClient;
        this.tableName = tableName;
    }

    @PostConstruct
    public void init() {
        employeeTable = dynamoDbEnhancedClient.table(tableName, TableSchema.fromBean(Employee.class));
        createTableIfNotExists();
    }

    private void createTableIfNotExists() {
        try {
            dynamoDbClient.describeTable(DescribeTableRequest.builder()
                    .tableName(tableName)
                    .build());
            logger.info("Table {} already exists", tableName);
        } catch (ResourceNotFoundException e) {
            logger.info("Creating table {}", tableName);
            CreateTableRequest createTableRequest = CreateTableRequest.builder()
                    .tableName(tableName)
                    .keySchema(KeySchemaElement.builder()
                            .attributeName("employeeId")
                            .keyType(KeyType.HASH)
                            .build())
                    .attributeDefinitions(AttributeDefinition.builder()
                            .attributeName("employeeId")
                            .attributeType(ScalarAttributeType.S)
                            .build())
                    .billingMode(BillingMode.PAY_PER_REQUEST)
                    .build();

            dynamoDbClient.createTable(createTableRequest);
            logger.info("Table {} created successfully", tableName);
        }
    }

    public Employee save(Employee employee) {
        logger.debug("Saving employee: {}", employee);
        employeeTable.putItem(employee);
        return employee;
    }

    public Optional<Employee> findById(String employeeId) {
        logger.debug("Finding employee by id: {}", employeeId);
        Key key = Key.builder().partitionValue(employeeId).build();
        Employee employee = employeeTable.getItem(key);
        return Optional.ofNullable(employee);
    }

    public List<Employee> findAll() {
        logger.debug("Finding all employees");
        return employeeTable.scan().items().stream().collect(Collectors.toList());
    }

    public Employee update(Employee employee) {
        logger.debug("Updating employee: {}", employee);
        employeeTable.updateItem(employee);
        return employee;
    }

    public void deleteById(String employeeId) {
        logger.debug("Deleting employee by id: {}", employeeId);
        Key key = Key.builder().partitionValue(employeeId).build();
        employeeTable.deleteItem(key);
    }

    public boolean existsById(String employeeId) {
        return findById(employeeId).isPresent();
    }
}
