package dao;

import java.util.List;
import model.Feedback;

/**
 * What the app can do with patient feedback in the database.
 *
 * @author abhas
 */
public interface FeedbackDao {

    boolean addFeedback(Feedback feedback);

    List<Feedback> getAllFeedback();

    List<Feedback> getFeedbackByPatient(int userId);

    boolean updateFeedback(Feedback feedback);
}