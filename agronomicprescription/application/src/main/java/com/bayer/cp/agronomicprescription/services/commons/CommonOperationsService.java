package com.bayer.cp.agronomicprescription.services.commons;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public class CommonOperationsService<R,K> {
    
    public JpaRepository<R, K> repo;
    private final Logger logger = LoggerFactory.getLogger(getClass());

    public R save(R entity){
        return repo.save(entity);
    }

    public List<R> saveAll(Iterable<R> entities){
        return repo.saveAll(entities);
    }

    public List<R> saveAllAndFlush(Iterable<R> entities){
        return repo.saveAllAndFlush(entities);
    }
    public List<R> findAll(){
        return repo.findAll();
    }

    public List<R> findAllById(Iterable<K> ids){
        return repo.findAllById(ids);
    }

    public R findById(K key){
        return repo.findById(key).orElse(null);
    }

    public void delete(R entity){
        repo.delete(entity);
    }

    public void deleteById(K key){
         repo.deleteById(key);              
    }

    public boolean isUpdateAllowed(K key, R requestEntity){
        boolean isUpdateAllowed = true;       
        if(!repo.existsById(key)){
            isUpdateAllowed = false;
        }
        return isUpdateAllowed;
    }

    /**
     * To get cwid  when we login through Bayer Azure AD on Fiori App.
     * @return CWID
     */
    public String getUserCWID() {   
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication(); 
        String userName = authentication.getName();   // ex: user/avzseko2k.accounts.ondemand.com/ehmug 
        // extract user id from user name
        logger.info("#999 user name is {}", userName);
        String cwid = userName.length() <= 5 ? userName : userName.substring(userName.length() - 5);
        return cwid.toUpperCase();
    }
}
