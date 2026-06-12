import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

/**
 * NFLDatabase.java
 * A Java Swing GUI application for searching and managing NFL team and player data
 * backed by a MySQL database.
 *
 * Setup:
 *   1. Run schema.sql to initialize the nfl_db database.
 *   2. Update DB_USER and DB_PASS below (or set them as environment variables).
 *   3. Compile: javac -cp .:mysql-connector-j-*.jar NFLDatabase.java
 *   4. Run:     java  -cp .:mysql-connector-j-*.jar NFLDatabase
 */
public class NFLDatabase extends JFrame {

    // --- Database connection settings ---
    private static final String DB_URL  = "jdbc:mysql://localhost:3306/nfl_db";
    private static final String DB_USER = System.getenv("DB_USER") != null
            ? System.getenv("DB_USER") : "root";
    private static final String DB_PASS = System.getenv("DB_PASS") != null
            ? System.getenv("DB_PASS") : "";

    private Connection conn;

    // --- UI components ---
    private JTabbedPane tabs;

    // Team search
    private JTextField teamSearchField;
    private JComboBox<String> conferenceFilter;
    private JComboBox<String> divisionFilter;
    private JTable teamTable;
    private DefaultTableModel teamModel;

    // Player search
    private JTextField playerSearchField;
    private JComboBox<String> positionFilter;
    private JTable playerTable;
    private DefaultTableModel playerModel;

    // Add team
    private JTextField addTeamName, addTeamCity, addTeamStadium, addTeamCoach, addTeamFounded;
    private JComboBox<String> addConference, addDivision;

    // Add player
    private JTextField addFirstName, addLastName, addJersey, addAge, addExp;
    private JComboBox<String> addPosition;
    private JComboBox<String> addTeamCombo;

    public NFLDatabase() {
        super("NFL Team Database");
        connectToDatabase();
        buildUI();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 620);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    // -------------------------------------------------------------------------
    // Database connection
    // -------------------------------------------------------------------------
    private void connectToDatabase() {
        try {
            conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Could not connect to MySQL:\n" + e.getMessage()
                + "\n\nMake sure MySQL is running and schema.sql has been executed.",
                "Connection Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // -------------------------------------------------------------------------
    // UI construction
    // -------------------------------------------------------------------------
    private void buildUI() {
        tabs = new JTabbedPane();
        tabs.addTab("Search Teams",   buildTeamSearchPanel());
        tabs.addTab("Search Players", buildPlayerSearchPanel());
        tabs.addTab("Add Team",       buildAddTeamPanel());
        tabs.addTab("Add Player",     buildAddPlayerPanel());
        add(tabs);
    }

    // --- Team search panel ---
    private JPanel buildTeamSearchPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Filter bar
        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        teamSearchField  = new JTextField(14);
        conferenceFilter = new JComboBox<>(new String[]{"All", "AFC", "NFC"});
        divisionFilter   = new JComboBox<>(new String[]{"All", "North", "South", "East", "West"});
        JButton searchBtn = new JButton("Search");

        filters.add(new JLabel("Name/City:"));  filters.add(teamSearchField);
        filters.add(new JLabel("Conference:")); filters.add(conferenceFilter);
        filters.add(new JLabel("Division:"));   filters.add(divisionFilter);
        filters.add(searchBtn);

        // Results table
        String[] cols = {"ID", "City", "Team", "Conference", "Division", "Stadium", "Head Coach", "Founded"};
        teamModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        teamTable = new JTable(teamModel);
        teamTable.getColumnModel().getColumn(0).setMaxWidth(40);

        searchBtn.addActionListener(e -> searchTeams());
        searchTeams(); // load all on startup

        panel.add(filters, BorderLayout.NORTH);
        panel.add(new JScrollPane(teamTable), BorderLayout.CENTER);
        return panel;
    }

    private void searchTeams() {
        teamModel.setRowCount(0);
        String kw   = teamSearchField.getText().trim();
        String conf = (String) conferenceFilter.getSelectedItem();
        String div  = (String) divisionFilter.getSelectedItem();

        StringBuilder sql = new StringBuilder(
            "SELECT team_id, city, name, conference, division, stadium, head_coach, founded FROM teams WHERE 1=1");
        if (!kw.isEmpty())           sql.append(" AND (name LIKE ? OR city LIKE ?)");
        if (!conf.equals("All"))     sql.append(" AND conference = ?");
        if (!div.equals("All"))      sql.append(" AND division = ?");
        sql.append(" ORDER BY conference, division, name");

        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            if (!kw.isEmpty()) { ps.setString(idx++, "%" + kw + "%"); ps.setString(idx++, "%" + kw + "%"); }
            if (!conf.equals("All")) ps.setString(idx++, conf);
            if (!div.equals("All"))  ps.setString(idx++, div);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                teamModel.addRow(new Object[]{
                    rs.getInt("team_id"), rs.getString("city"), rs.getString("name"),
                    rs.getString("conference"), rs.getString("division"),
                    rs.getString("stadium"), rs.getString("head_coach"), rs.getInt("founded")
                });
            }
        } catch (SQLException e) {
            showError("Team search failed", e);
        }
    }

    // --- Player search panel ---
    private JPanel buildPlayerSearchPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        playerSearchField = new JTextField(14);
        positionFilter    = new JComboBox<>(new String[]{"All", "QB", "RB", "WR", "TE", "OL", "DL", "LB", "DB", "K", "P"});
        JButton searchBtn = new JButton("Search");

        filters.add(new JLabel("Last Name:")); filters.add(playerSearchField);
        filters.add(new JLabel("Position:"));  filters.add(positionFilter);
        filters.add(searchBtn);

        String[] cols = {"ID", "First Name", "Last Name", "Position", "#", "Age", "Exp", "Team"};
        playerModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        playerTable = new JTable(playerModel);

        searchBtn.addActionListener(e -> searchPlayers());
        searchPlayers();

        panel.add(filters, BorderLayout.NORTH);
        panel.add(new JScrollPane(playerTable), BorderLayout.CENTER);
        return panel;
    }

    private void searchPlayers() {
        playerModel.setRowCount(0);
        String kw  = playerSearchField.getText().trim();
        String pos = (String) positionFilter.getSelectedItem();

        StringBuilder sql = new StringBuilder(
            "SELECT p.player_id, p.first_name, p.last_name, p.position, p.jersey_num, " +
            "p.age, p.years_exp, t.name AS team " +
            "FROM players p JOIN teams t ON p.team_id = t.team_id WHERE 1=1");
        if (!kw.isEmpty())          sql.append(" AND (p.last_name LIKE ? OR p.first_name LIKE ?)");
        if (!pos.equals("All"))     sql.append(" AND p.position = ?");
        sql.append(" ORDER BY p.last_name, p.first_name");

        try (PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            if (!kw.isEmpty()) { ps.setString(idx++, "%" + kw + "%"); ps.setString(idx++, "%" + kw + "%"); }
            if (!pos.equals("All")) ps.setString(idx++, pos);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                playerModel.addRow(new Object[]{
                    rs.getInt("player_id"), rs.getString("first_name"), rs.getString("last_name"),
                    rs.getString("position"), rs.getInt("jersey_num"),
                    rs.getInt("age"), rs.getInt("years_exp"), rs.getString("team")
                });
            }
        } catch (SQLException e) {
            showError("Player search failed", e);
        }
    }

    // --- Add team panel ---
    private JPanel buildAddTeamPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.anchor = GridBagConstraints.WEST;

        addTeamName    = new JTextField(20);
        addTeamCity    = new JTextField(20);
        addTeamStadium = new JTextField(20);
        addTeamCoach   = new JTextField(20);
        addTeamFounded = new JTextField(6);
        addConference  = new JComboBox<>(new String[]{"AFC", "NFC"});
        addDivision    = new JComboBox<>(new String[]{"North", "South", "East", "West"});
        JButton addBtn = new JButton("Add Team");

        Object[][] fields = {
            {"Team Name:", addTeamName},   {"City:", addTeamCity},
            {"Conference:", addConference}, {"Division:", addDivision},
            {"Stadium:", addTeamStadium},  {"Head Coach:", addTeamCoach},
            {"Founded:", addTeamFounded}
        };

        int row = 0;
        for (Object[] f : fields) {
            c.gridx = 0; c.gridy = row; panel.add(new JLabel((String) f[0]), c);
            c.gridx = 1; panel.add((Component) f[1], c);
            row++;
        }
        c.gridx = 1; c.gridy = row;
        panel.add(addBtn, c);

        addBtn.addActionListener(e -> addTeam());
        return panel;
    }

    private void addTeam() {
        String name = addTeamName.getText().trim();
        String city = addTeamCity.getText().trim();
        if (name.isEmpty() || city.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name and City are required.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String sql = "INSERT INTO teams (name, city, conference, division, stadium, head_coach, founded) VALUES (?,?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, city);
            ps.setString(3, (String) addConference.getSelectedItem());
            ps.setString(4, (String) addDivision.getSelectedItem());
            ps.setString(5, addTeamStadium.getText().trim());
            ps.setString(6, addTeamCoach.getText().trim());
            String foundedStr = addTeamFounded.getText().trim();
            ps.setInt(7, foundedStr.isEmpty() ? 0 : Integer.parseInt(foundedStr));
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Team added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            addTeamName.setText(""); addTeamCity.setText(""); addTeamStadium.setText("");
            addTeamCoach.setText(""); addTeamFounded.setText("");
        } catch (SQLException | NumberFormatException e) {
            showError("Failed to add team", e);
        }
    }

    // --- Add player panel ---
    private JPanel buildAddPlayerPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.anchor = GridBagConstraints.WEST;

        addFirstName = new JTextField(15);
        addLastName  = new JTextField(15);
        addJersey    = new JTextField(5);
        addAge       = new JTextField(5);
        addExp       = new JTextField(5);
        addPosition  = new JComboBox<>(new String[]{"QB","RB","WR","TE","OL","DL","LB","DB","K","P"});
        addTeamCombo = new JComboBox<>();
        loadTeamsIntoCombo();
        JButton addBtn = new JButton("Add Player");

        Object[][] fields = {
            {"First Name:", addFirstName}, {"Last Name:", addLastName},
            {"Position:", addPosition},    {"Team:", addTeamCombo},
            {"Jersey #:", addJersey},      {"Age:", addAge},
            {"Years Exp:", addExp}
        };

        int row = 0;
        for (Object[] f : fields) {
            c.gridx = 0; c.gridy = row; panel.add(new JLabel((String) f[0]), c);
            c.gridx = 1; panel.add((Component) f[1], c);
            row++;
        }
        c.gridx = 1; c.gridy = row;
        panel.add(addBtn, c);

        addBtn.addActionListener(e -> addPlayer());
        return panel;
    }

    private void loadTeamsIntoCombo() {
        addTeamCombo.removeAllItems();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT team_id, city, name FROM teams ORDER BY conference, name")) {
            while (rs.next()) {
                addTeamCombo.addItem(rs.getInt("team_id") + " - " + rs.getString("city") + " " + rs.getString("name"));
            }
        } catch (SQLException e) {
            showError("Could not load teams", e);
        }
    }

    private void addPlayer() {
        String first = addFirstName.getText().trim();
        String last  = addLastName.getText().trim();
        if (first.isEmpty() || last.isEmpty() || addTeamCombo.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "First name, last name, and team are required.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String teamEntry = (String) addTeamCombo.getSelectedItem();
        int teamId = Integer.parseInt(teamEntry.split(" - ")[0]);
        String sql = "INSERT INTO players (team_id, first_name, last_name, position, jersey_num, age, years_exp) VALUES (?,?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, teamId);
            ps.setString(2, first);
            ps.setString(3, last);
            ps.setString(4, (String) addPosition.getSelectedItem());
            ps.setInt(5, addJersey.getText().trim().isEmpty() ? 0 : Integer.parseInt(addJersey.getText().trim()));
            ps.setInt(6, addAge.getText().trim().isEmpty()    ? 0 : Integer.parseInt(addAge.getText().trim()));
            ps.setInt(7, addExp.getText().trim().isEmpty()    ? 0 : Integer.parseInt(addExp.getText().trim()));
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Player added!", "Success", JOptionPane.INFORMATION_MESSAGE);
            addFirstName.setText(""); addLastName.setText(""); addJersey.setText(""); addAge.setText(""); addExp.setText("");
        } catch (SQLException | NumberFormatException e) {
            showError("Failed to add player", e);
        }
    }

    private void showError(String msg, Exception e) {
        JOptionPane.showMessageDialog(this, msg + ":\n" + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(NFLDatabase::new);
    }
}
