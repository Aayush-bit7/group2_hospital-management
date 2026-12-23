package dao;

import java.util.List;
import model.HealthCard;

/**
 * What the app can do with digital health cards in the database.
 *
 * @author abhas
 */
public interface HealthCardDao {

    HealthCard getCurrentCard(int userId);

    HealthCard findByNumber(String cardNumber);

    List<HealthCard> getAllCards();

    boolean giveNewCard(int userId);

    boolean reportLost(int userId);
}