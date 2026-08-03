**We started with making a parent pom.xml file that connects all the microservices**


**<?xml version="1.0" encoding="UTF-8"?>**

**<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"**

&#x09;**xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">**

&#x09;**<modelVersion>4.0.0</modelVersion>**



&#x09;**<groupId>com.foodapp</groupId>**

&#x09;**<artifactId>food-delivery-app</artifactId>**

&#x09;**<version>0.0.1-SNAPSHOT</version>**

&#x09;**<packaging>pom</packaging>**



&#x09;**<name>food-delivery-app</name>**

&#x09;**<description>Aggregator for Food Delivery microservices</description>**



&#x09;**<modules>**

&#x09;	**<module>auth-service</module>**

&#x09;	**<module>restaurant-service</module>**

&#x09;	**<module>order-service</module>**

&#x09;	**<module>delivery-service</module>**

&#x09;	**<module>infra-config-service</module>**

&#x09;	**<module>infra-discovery-service</module>**

&#x09;	**<module>infra-api-gateway</module>**

&#x09;	**<module>hello-service</module>**



&#x09;**</modules>**

**</project>**



**1. Definition of "Actuator" (a completely separate concept)**



**This is a different subject and should not be confused with the previous one. An actuator is a small component that you can integrate into any Spring Boot application. Once incorporated, your application automatically gains several built-in "status" web pages without requiring any additional coding. The primary page is a health check: by visiting /actuator/health, the response is {"status":"UP"}, which simply indicates that the application is running and operational.**



**2. Config-Server**



**This is where the configuration settings for all other microservices are stored.**



**How it distributes the correct settings**



**Each service has a unique name (for example, hello-service). When a service requests its configuration, the server searches in the folder for a file named after the service (hello-service.yml) along with a shared file called application.yml that applies to all services. It merges these files and returns the combined configuration.**



**You can verify this by accessing a URL formatted as /{service-name}/default. For instance, navigating to /hello-service/default will display the settings for hello-service in text format. (The term "default" here refers to the standard version without any special modifications and can be disregarded for now.)**



**Dependency - cloud-config-server**



**1. Add @EnableConfigServer annotation in the main InfraConfigServiceApplication.java file.**

**2. application.yml for all services.**

**3. hello-service.yml specifically for hello-service.**

**4. First, create a config-repo folder above all microservices and add the application.yml file along with other service-specific .yml files.**

**5. Then, in the config-service's application.yml file,**

**6. Include the following configuration:**



**server:**

&#x20; **port: 8888**



**spring:**

&#x20; **application:**

&#x20;   **name: config-service**

&#x20; **profiles:**

&#x20;   **active: native**

&#x20; **cloud:**

&#x20;   **config:**

&#x20;     **server:**

&#x20;       **native:**

&#x20;         **search-location: C:\\Users\\shahil.kumar\\Documents\\SpringBoot\\Personal Projects\\FoodDeliveryApp\\config-repo**

&#x20; **security:**

&#x20;   **user:**

&#x20;     **name: userconfig**

&#x20;     **password: password**

