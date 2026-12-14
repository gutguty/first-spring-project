package ru.gazprom.server.service;

import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import ru.gazprom.server.mapper.CardMapper;
import ru.gazprom.server.dto.CardDTO;
import ru.gazprom.server.exception.FieldRequiredError;
import ru.gazprom.server.exception.CardNotFoundError;
import ru.gazprom.server.model.Card;
import ru.gazprom.server.repository.CardRepository;

import static org.junit.jupiter.api.Assertions.*;


@DataJpaTest
@Import({CardService.class, CardMapper.class})
@Transactional
public class CardServiceTest {

    @Autowired
    private CardService cardService;

    @Autowired
    private CardRepository cardRepository;

    @BeforeEach
    void setCards() {
        cardRepository.deleteAll();
        cardRepository.save(new Card(null, "Shoes", BigDecimal.valueOf(1000), "shoes.png", null));
        cardRepository.save(new Card(null, "Shirts", BigDecimal.valueOf(2000), "shirts.png", null));
        cardRepository.save(new Card(null,"Trousers", BigDecimal.valueOf(3000), "trousers.png", null));
    }

    //Create test card
    @Test
    void createCardSuccess() {
        CardDTO created = cardService.createCard(new Card(null, "Jacket", BigDecimal.valueOf(5000), "jacket.png", null)).getData();
        assertEquals(4, cardService.getAllCards().getData().size());
        assertEquals("Jacket", created.getTitle());
        assertNotNull(created.getId());
    }

    @Test
    void createCardEmptyTitle() {
        assertInstanceOf(FieldRequiredError.class,
                cardService.createCard(new Card(null, "", BigDecimal.valueOf(2000), "shirts.png", null)).getListErrors().getFirst());
    }

    @Test
    void createCardSpaceTitle() {
        assertInstanceOf(FieldRequiredError.class,
                cardService.createCard(new Card(null, "    ", BigDecimal.valueOf(2000), "shirts.png", null)).getListErrors().getFirst());
    }

    @Test
    void createCardZeroPrice() {
        assertInstanceOf(FieldRequiredError.class,
                cardService.createCard(new Card(null, "Shirts", BigDecimal.valueOf(0), "shirts.png", null)).getListErrors().getFirst());
    }

    @Test
    void createCardNegativePrice() {
        assertInstanceOf(FieldRequiredError.class,
                cardService.createCard(new Card(null, "Shirts", BigDecimal.valueOf(-100), "shirts.png", null)).getListErrors().getFirst());
    }

    @Test
    void createCardNullTitle() {
        assertInstanceOf(FieldRequiredError.class,
                cardService.createCard(new Card(null, null, BigDecimal.valueOf(1000), "shoes.png", null)).getListErrors().getFirst());
    }

    @Test
    void createCardNullPrice() {
        assertInstanceOf(FieldRequiredError.class,
                cardService.createCard(new Card(null, "Shirt", null, "shoes.png", null)).getListErrors().getFirst());
    }

    //getTestCard
    @Test
    void getAllCardsTest() {
        var result = cardService.getAllCards().getData();
        assertEquals(3, result.size());
    }

    @Test
    void getCardById() {
        Long id = cardRepository.findAll().getFirst().getId();
        CardDTO result = cardService.getCardById(id).getData();
        assertEquals("Shoes", result.getTitle());
        assertEquals(0, BigDecimal.valueOf(1000).compareTo(result.getPrice()));
    }

    @Test
    void getInvalidId() {
        assertInstanceOf(CardNotFoundError.class,
                cardService.getCardById(999L).getListErrors().getFirst());
    }

    //deleteTestCard
    @Test
    void deleteCardById() {
        Long id = cardRepository.findAll().getFirst().getId();
        cardService.deleteCard(id);
        assertEquals(2, cardService.getAllCards().getData().size());
    }

    @Test
    void deleteCardByIdNotFoundCard() {
        Long id = cardRepository.findAll().getFirst().getId();
        cardService.deleteCard(id);
        assertInstanceOf(CardNotFoundError.class,
                cardService.getCardById(id).getListErrors().getFirst());
    }

    @Test
    void deleteInvalidId() {
        assertInstanceOf(CardNotFoundError.class,
                cardService.deleteCard(999L).getListErrors().getFirst());
    }

    //updateTestCard
    @Test
    void updateCardById() {
        Long id = cardRepository.findAll().getFirst().getId();
        var newCard = new Card(null, "Laptop", BigDecimal.valueOf(15000), "laptop.png", null);
        var updatedCard = cardService.updateCardById(id, newCard).getData();
        assertEquals(id, updatedCard.getId());
        assertEquals("Laptop", updatedCard.getTitle());
        assertEquals(0, BigDecimal.valueOf(15000).compareTo(updatedCard.getPrice()));
    }

    @Test
    void updateInvalidId() {
        var expected = new Card(2L, "Laptop", BigDecimal.valueOf(15000), "laptop.png", null);

        assertInstanceOf(CardNotFoundError.class,
                cardService.updateCardById(999L, expected).getListErrors().getFirst());
    }
}
