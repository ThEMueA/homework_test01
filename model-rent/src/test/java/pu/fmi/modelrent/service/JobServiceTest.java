package pu.fmi.modelrent.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.ClassOrderer.ClassName;
import org.junit.jupiter.api.function.Executable;
import pu.fmi.modelrent.exception.ModelRentException;
import pu.fmi.modelrent.model.Client;
import pu.fmi.modelrent.model.Job;
import pu.fmi.modelrent.model.enums.JobStatus;
import pu.fmi.modelrent.model.enums.Role;
import pu.fmi.modelrent.repository.ModelRepository;

import java.math.BigDecimal;
import java.util.logging.Level;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class JobServiceTest {

    private JobService jobService;
    private ModelRepository modelRepository;
    private PriceCalculator priceCalculator;
    private static final Logger LOGGER = Logger.getLogger( ClassName.class.getName() );


    @BeforeEach
    void setUp(){
        modelRepository = new ModelRepository();
        priceCalculator = new PriceCalculator();

        jobService = new JobService(modelRepository, priceCalculator);
    }

    @Test
    void testThatStudentCanCreateJobWith_10_000_tokens(){

        Client client = new Client(
                "Tsvetan Ivanov",
                Role.STUDENT
        );

       Job job = jobService.submitJob(client,
                "maritsa-small-1",
                10_000
       );

       BigDecimal expectedPrice = new BigDecimal("0.50");

       assertEquals(JobStatus.QUEUED, job.getStatus());
       assertEquals(10_000, job.getTokens());
       assertEquals("maritsa-small-1", job.getModel().getName());
       assertEquals(Role.STUDENT, job.getClient().getRole());

       assertEquals(0, expectedPrice.compareTo(job.getPrice()));
    }

    @Test
    void testThatStudentCannotUseLargeModel(){

        Client client = new Client(
                "Tsvetan Ivanov",
                Role.STUDENT);

        Executable task = () -> jobService.submitJob(client,
                "rodopi-large-1",
                10_000);

        ModelRentException exception = assertThrowsExactly(
                ModelRentException.class,
                task
        );

        assertEquals(
                "Role does not allow this model",
                exception.getMessage()
        );
    }

    
    
    @Test
    @DisplayName("Тестваме, че студент не може да ползва модел ако е прехвърлил лимита")
    void testThatStudentCannotUseModel(){

        Client client = new Client(
                "Iliyan Ilchev",
                Role.STUDENT);

        client.addUsedTokens(150_000);
        
        Executable task = () -> jobService.submitJob(client,
                "maritsa-small-1",
                60_000);

        ModelRentException exception = assertThrowsExactly(
                ModelRentException.class,
                task
        );

        
      	LOGGER.log(Level.INFO, " message   " + exception.getMessage());
        
        assertEquals(
        		"Monthly quota exceeded",
                exception.getMessage()
        );
    }
    
    
    
    @Test
    @DisplayName("Тестваме, че на модел не могат да вървят две задачи едновременно")
    void testThatTwoJobsCannotRunAtTheSameTimeOnTheSameModel(){

    	  Client client = new Client(
                  "Iliyan Ilchev",
                  Role.STUDENT);
    	  
       Job jobOne = jobService.submitJob(client,
                "maritsa-small-2",
                15_000
       );
       
       Job jobTwo = jobService.submitJob(client,
    		   "maritsa-small-2",
    		   25_000
        );
       
       jobService.startJob(jobOne.getId());

       Executable task = () -> jobService.startJob(jobTwo.getId());

       ModelRentException exception = assertThrowsExactly(
               ModelRentException.class,
               task
       );
       

     	LOGGER.log(Level.INFO, " message   " + exception.getMessage());
       
       assertEquals(
       		"Model is busy",
               exception.getMessage()
       );
       
       
       
       
    }

}
