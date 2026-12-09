package com.atn.demo.config;

import javax.sql.DataSource;

import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.ItemProcessor;
import org.springframework.batch.infrastructure.item.database.BeanPropertyItemSqlParameterSourceProvider;
import org.springframework.batch.infrastructure.item.database.JdbcBatchItemWriter;
import org.springframework.batch.infrastructure.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.batch.infrastructure.item.file.mapping.BeanWrapperFieldSetMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import com.atn.demo.domain.Product;
import com.atn.demo.processor.JobCompletionNotificationListener;
import com.atn.demo.processor.ProductItemProcessor;

@Configuration
@EnableBatchProcessing
public class BatchConfig {

	@Bean
	Job importProductJob(JobRepository jobRepository, Step productStep, JobCompletionNotificationListener listener) {
		return new JobBuilder("importProductJob", jobRepository).listener(listener).start(productStep).build();
	}

	@Bean
	Step productStep(JobRepository jobRepository, FlatFileItemReader<Product> productItemReader,
			ItemProcessor<Product, Product> productItemProcessor, JdbcBatchItemWriter<Product> productItemWriter) {
		return new StepBuilder("productStep", jobRepository).<Product, Product>chunk(10).reader(productItemReader)
				.processor(productItemProcessor).writer(productItemWriter).faultTolerant().skipLimit(20).build();
	}

	@Bean
	FlatFileItemReader<Product> productItemReader() {
		return new FlatFileItemReaderBuilder<Product>().name("productItemReader")
				.resource(new ClassPathResource("product_data.csv")).delimited().delimiter(",")
				.names(new String[] { "name", "category", "quantity", "price" }).linesToSkip(1)
				.fieldSetMapper(new BeanWrapperFieldSetMapper<Product>() {
					{
						setTargetType(Product.class);
					}
				}).build();
	}

	@Bean
	ItemProcessor<Product, Product> productItemProcessor() {
		return new ProductItemProcessor();
			
	}

	@Bean
	JdbcBatchItemWriter<Product> productItemWriter(DataSource dataSource) {
		return new JdbcBatchItemWriterBuilder<Product>()
				.itemSqlParameterSourceProvider(new BeanPropertyItemSqlParameterSourceProvider<>())
				.sql("INSERT INTO Product (product_id, name, category, quantity, price) VALUES (NEXT VALUE FOR id_seq, :name, :category, :quantity, :price)")
				.dataSource(dataSource).build();
	}

}
