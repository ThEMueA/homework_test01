package pu.fmi.modelrent.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.ClassOrderer.ClassName;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;


import pu.fmi.modelrent.exception.ModelRentException;
import pu.fmi.modelrent.model.AiModel;
import pu.fmi.modelrent.model.enums.ModelSize;
import pu.fmi.modelrent.model.enums.Role;

public class PriceCalculatorTest {

    private AiModel model;
    private PriceCalculator priceCalculator;
    private static final Logger LOGGER = Logger.getLogger( ClassName.class.getName() );

    @BeforeEach
    void setUp(){
        model = new AiModel(
                "trakia-medium-1",
                    ModelSize.MEDIUM,
                    new BigDecimal("0.40")
        );

        priceCalculator = new PriceCalculator();
    }
  
    
    @Test
    @DisplayName("Тестваме, ако  role е null")
    void testWhenRoleIsNull(){

        ModelRentException exception = assertThrows(ModelRentException.class,
                () -> priceCalculator.calculate(
                model,
                10_000,
                null)
        );

        
        
        assertEquals("Role is required", exception.getMessage());
    }
    
    
    
   /* 
    STUDENT с 2 000 000 токена: отстъпка за роля и отстъпка за обем заедно;
    PARTNER с точно 1 000 000 токена: на границата, без отстъпка за обем;
    PARTNER с 1 000 001 токена: над границата, с отстъпка за обем;
    по един ред за PHD и TEACHER с брой токени по ваш избор.
    */
    
    @ParameterizedTest
    @CsvSource({
        "STUDENT,        	2000000,    360.00",
        "PARTNER,           1000000,    400.00",
        "PARTNER,           1000001,    360.00",
        "PHD,         	    2000000,    504.00",
        "TEACHER,           2000000,    576.00",
    })
    @DisplayName("Цена за различни роли и обеми")
    void testWhenRoleIsNull(String role, String tokens, String val){
    	
    	BigDecimal calculatedPrice =
                 priceCalculator.calculate(
                         model,
                         Integer.parseInt(tokens),
                        Role.valueOf(role)
                 );
    	
    	LOGGER.log(Level.INFO, " value of bigDecimal " + calculatedPrice);
         
         assertEquals(calculatedPrice.doubleValue(),Double.parseDouble(val));
    	
    	
    }
    
    
    
    @Test
    void testThatPartnerHaveNoDiscount(){
        BigDecimal calculatedPrice =
                priceCalculator.calculate(
                        model,
                        10_000,
                        Role.PARTNER
                );

        assertEquals(4.00, calculatedPrice.doubleValue());
    }

    @Test
    void testThatStudentsHaveDiscount(){
        BigDecimal calculatedPrice =
                priceCalculator.calculate(
                        model,
                        10_000,
                        Role.STUDENT
                );

        BigDecimal expectedPrice = new BigDecimal("2.00");

        assertEquals(0, expectedPrice.compareTo(calculatedPrice));
    }

    @Test
    void testThatTeacherHaveDiscount(){
        BigDecimal calculatedPrice =
                priceCalculator.calculate(
                        model,
                        10_000,
                        Role.TEACHER
                );

        BigDecimal expectedPrice = new BigDecimal("3.20");

        assertEquals(0, expectedPrice.compareTo(calculatedPrice));
    }

    @Test
    void testThatPhdHaveDiscount(){
        BigDecimal calculatedPrice =
                priceCalculator.calculate(
                        model,
                        10_000,
                        Role.PHD
                );

        BigDecimal expectedPrice = new BigDecimal("2.80");

        assertEquals(0, expectedPrice.compareTo(calculatedPrice));
    }

    @Test
    @DisplayName("Тестваме, че хвърля грешка, ако модела е null")
    void testThatAiModelIsRequired(){

        ModelRentException exception = assertThrows(ModelRentException.class,
                () -> priceCalculator.calculate(
                null,
                10_000,
                Role.PHD)
        );

        assertEquals("Model is required", exception.getMessage());
    }
}
