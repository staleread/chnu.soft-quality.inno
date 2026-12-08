package edu.chnu.ratushniak.repository;

import edu.chnu.ratushniak.model.Item;
import org.javers.spring.annotation.JaversSpringDataAuditable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@JaversSpringDataAuditable
@Repository
public interface ItemRepository extends MongoRepository<Item, String> {}
