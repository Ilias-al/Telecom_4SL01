package com.example.demo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.support.serializer.JacksonJsonSerializer;

import fr.tp.inf112.projects.graph.impl.BasicVertex;
import fr.tp.inf112.projects.robotsim.model.Component;
import fr.tp.inf112.projects.robotsim.model.Factory;
import fr.tp.inf112.projects.robotsim.model.shapes.PositionedShape;
import tools.jackson.databind.DefaultTyping;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.jsontype.BasicPolymorphicTypeValidator;
import tools.jackson.databind.jsontype.PolymorphicTypeValidator;

// For Kafka

@Configuration
public class SimulationServiceConfig {
	@Bean
	@Primary
	public ObjectMapper objectMapper() {
		final PolymorphicTypeValidator typeValidator =
			BasicPolymorphicTypeValidator.builder()
			.allowIfSubType(PositionedShape.class.getPackageName())
			.allowIfSubType(Component.class.getPackageName())
			.allowIfSubType(BasicVertex.class.getPackageName())
			.allowIfSubType(ArrayList.class.getName())
			.allowIfSubType(LinkedHashSet.class.getName())
			.build();
		final ObjectMapper objectMapper = JsonMapper.builder()
				.activateDefaultTyping(typeValidator, DefaultTyping.NON_FINAL).build();
	return objectMapper;
	}
	
	@Bean
	ProducerFactory<String, Factory> producerFactory(){
		final Map<String, Object> config = new HashMap<>();
		config.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG,
					ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG);
		
		final JacksonJsonSerializer<Factory> factorySerializer =
				new JacksonJsonSerializer<Factory>();
		
		return new DefaultKafkaProducerFactory<>(config,
										new StringSerializer(),factorySerializer);
	}
	
	@Bean
	@Primary
	KafkaTemplate<String, Factory> kafkaTemplate(){
		return new KafkaTemplate<>(producerFactory());
	}
}
