package net.harshdigest.journalApp.services;
import net.harshdigest.journalApp.entity.JournalEntry;
import net.harshdigest.journalApp.entity.User;
import net.harshdigest.journalApp.repository.JournalRepo;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;


@Component
public class JournalService {

    // dependency injection
    @Autowired
    private JournalRepo journalRepo;
    @Autowired
    private UserService userService;

    @Transactional
    public void saveEntry(JournalEntry journalEntry, String userName){
        try {
            User user = userService.findByUserName(userName);
            journalEntry.setDate(LocalDateTime.now());
            JournalEntry saved = journalRepo.save(journalEntry);
            user.getJournalEntries().add(saved);
            userService.saveEntry(user);
        } catch (Exception e){
            System.out.println("Exception " + e);
            throw new RuntimeException("Gadbad ho gyi hai kuch", e);
        }
    }

    public void saveEntry(JournalEntry journalEntry){
        journalRepo.save(journalEntry);
    }

    public void deleteEntry(ObjectId id, String userName){
        User user = userService.findByUserName(userName);
        user.getJournalEntries().removeIf(x -> x.getId().equals(id));
        userService.saveEntry(user);
        journalRepo.deleteById(id);
    }

    public Optional<JournalEntry> getEntryById(ObjectId id){
        return journalRepo.findById(id);
    }

    public List<JournalEntry> getAllEntries(){
        return journalRepo.findAll();
    }

}
