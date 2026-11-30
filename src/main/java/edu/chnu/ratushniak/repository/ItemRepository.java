package edu.chnu.ratushniak.repository;

import edu.chnu.ratushniak.model.Item;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ItemRepository extends MongoRepository<Item, String> {}
