package controller;

import dao.HealthCardDao;
import dao.HealthCardDaoImpl;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import model.HealthCard;
import view.AdminFeedbackView;

/**
 * Connects the Health cards tab in AdminFeedbackView (view) to the health cards in the database.
 *
 * @author abhas
 */
public class HealthCardController {

    private final HealthCardDao healthCardDao = new HealthCardDaoImpl();
    private final AdminFeedbackView cardView;
    private List<HealthCard> cardList = new ArrayList<>();

    public HealthCardController(AdminFeedbackView cardView) {
        this.cardView = cardView;
        cardView.addFindCardListener(new FindCardListener());
        cardView.addCardSelectionListener(new CardSelectionListener());
        cardView.addNewCardListener(new NewCardListener());
        loadCards();
    }

    class FindCardListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String cardNumber = cardView.getCardIdField().getText().trim();
            if (cardNumber.isEmpty()) {
                JOptionPane.showMessageDialog(cardView, "Please scan or type a card ID.");
                return;
            }
            HealthCard card = healthCardDao.findByNumber(cardNumber);
            loadCards();
            if (card == null) {
                JOptionPane.showMessageDialog(cardView, "No card was found with this ID.");
                return;
            }
            selectCard(card.getCardId());
            if (!card.getStatus().equals("Active")) {
                JOptionPane.showMessageDialog(cardView, "This card is not active. Its status is " + card.getStatus() + ".");
            }
        }
    }

    class CardSelectionListener implements ListSelectionListener {
        @Override
        public void valueChanged(ListSelectionEvent e) {
            showSelectedCard();
        }
    }

    class NewCardListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int row = cardView.getCardsTable().getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(cardView, "Please select a card in the table first.");
                return;
            }
            HealthCard card = healthCardDao.findByNumber(cardList.get(row).getCardNumber());
            if (card == null || !card.getStatus().equals("Lost")) {
                JOptionPane.showMessageDialog(cardView, "Only a lost card can be replaced.");
                loadCards();
                return;
            }
            if (healthCardDao.giveNewCard(card.getUserId())) {
                HealthCard newCard = healthCardDao.getCurrentCard(card.getUserId());
                loadCards();
                selectCard(newCard.getCardId());
                JOptionPane.showMessageDialog(cardView, "The new card is " + newCard.getCardNumber() + ".");
            } else {
                JOptionPane.showMessageDialog(cardView, "Could not give a new card. Please try again.");
            }
        }
    }

    private void loadCards() {
        DefaultTableModel model = (DefaultTableModel) cardView.getCardsTable().getModel();
        model.setRowCount(0);
        cardList = healthCardDao.getAllCards();
        for (HealthCard card : cardList) {
            model.addRow(new Object[]{card.getPatientName(), card.getCardNumber(), card.getStatus(), card.getIssuedAt()});
        }
        showSelectedCard();
    }

    private void selectCard(int cardId) {
        for (int row = 0; row < cardList.size(); row++) {
            if (cardList.get(row).getCardId() == cardId) {
                cardView.getCardsTable().setRowSelectionInterval(row, row);
                cardView.getCardsTable().scrollRectToVisible(cardView.getCardsTable().getCellRect(row, 0, true));
            }
        }
    }

    private void showSelectedCard() {
        int row = cardView.getCardsTable().getSelectedRow();
        if (row < 0 || row >= cardList.size()) {
            cardView.getSelectedCardLabel().setText("Select a card in the table");
            cardView.getCardPhoneLabel().setText("Phone: -");
            cardView.getCardBirthDateLabel().setText("Date of birth: -");
            cardView.getCardAddressLabel().setText("Address: -");
            cardView.getCardLastVisitLabel().setText("Last visit: -");
            return;
        }
        HealthCard card = cardList.get(row);
        cardView.getSelectedCardLabel().setText(card.getPatientName() + "  |  " + card.getCardNumber());
        cardView.getCardPhoneLabel().setText("Phone: " + card.getPhone());
        cardView.getCardBirthDateLabel().setText("Date of birth: " + (card.getBirthDate().isEmpty() ? "-" : card.getBirthDate()));
        cardView.getCardAddressLabel().setText("Address: " + (card.getAddress().isEmpty() ? "-" : card.getAddress()));
        cardView.getCardLastVisitLabel().setText("Last visit: " + (card.getLastVisit().isEmpty() ? "No visit yet" : card.getLastVisit()));
    }
}
