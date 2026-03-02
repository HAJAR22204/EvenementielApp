package eventmanagementsystem1;

import com.eventmanagement.dao.EventDAO;
import com.eventmanagement.dao.ParticipantDAO;
import com.eventmanagement.dao.RegistrationDAO;
import com.eventmanagement.dao.impl.EventDAOImpl;
import com.eventmanagement.dao.impl.ParticipantDAOImpl;
import com.eventmanagement.dao.impl.RegistrationDAOImpl;
import com.eventmanagement.model.Event;
import com.eventmanagement.model.Participant;
import com.eventmanagement.model.Registration;
import com.eventmanagement.util.DatabaseConnection;
import com.eventmanagement.view.MainFrame;

import java.time.LocalDate;
import java.util.List;

public class EventManagementSystem1 {

    public static void main(String[] args) {
    java.awt.EventQueue.invokeLater(() -> {
            new MainFrame().setVisible(true);
        });
}
}