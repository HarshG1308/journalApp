package net.harshdigest.journalApp.repository;

import net.harshdigest.journalApp.entity.User;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;


// ORM object relational mapping : It is a technique to map java objects to database tables
// allows developers to interact with relational database using oops concepts

// JPA java persistence api: it is a way to achieve to orm they are set of rules to implement orm using ORM tools(persistence provider ex hibernate, eclipselink, openjpa)
// Spring data jpa : it is built on JPA more abstract easy to use
// JPA is used with relational databases not with MongoDB (no sql)
// we use spring data mongodb as persistence provider
// query method dsl and criteria api : simple and convenient way to make queries based on method naming convention while criteria api offers more dynamic
// and programmatic approach for building complex and custom queries

public interface UserRepo extends MongoRepository<User, ObjectId> {
    User findByUserName(String username);
}
