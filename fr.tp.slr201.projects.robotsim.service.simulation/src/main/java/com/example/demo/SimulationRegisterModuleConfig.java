package com.example.demo;

import java.util.ArrayList;
import java.util.LinkedHashSet;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import fr.tp.inf112.projects.graph.impl.BasicVertex;
import fr.tp.inf112.projects.robotsim.model.Component;
import fr.tp.inf112.projects.robotsim.model.shapes.PositionedShape;
import tools.jackson.databind.DefaultTyping;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.jsontype.BasicPolymorphicTypeValidator;
import tools.jackson.databind.jsontype.PolymorphicTypeValidator;


@Configuration
public class SimulationRegisterModuleConfig {
	@Bean("MonMapperQuiMarchePas")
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
}
