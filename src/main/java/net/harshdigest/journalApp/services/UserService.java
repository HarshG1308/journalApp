package net.harshdigest.journalApp.services;
import net.harshdigest.journalApp.entity.JournalEntry;
import net.harshdigest.journalApp.entity.User;
import net.harshdigest.journalApp.repository.UserRepo;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;


@Component
public class UserService {
    // dependency injection
    @Autowired
    private UserRepo userRepo;

    public void saveEntry(User userEntry){
        userRepo.save(userEntry);
    }

    public void deleteEntry(ObjectId id){
        userRepo.deleteById(id);
    }

    public Optional<User> getEntryById(ObjectId id){
        return userRepo.findById(id);
    }

    public List<User> getAllEntries(){
        return userRepo.findAll();
    }

    public User findByUserName(String username){
        return userRepo.findByUserName(username);
    }
}
