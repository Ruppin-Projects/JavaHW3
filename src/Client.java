import java.util.Objects;

public class Client {

    private String userName;
    private String userPass;
    private String academicStatus;


    private int years;
    private boolean isLoggedIn = false;

    public Client() {
        this("", "", "", 0);
    }

    public Client(String userName, String userPass, String academicStatus, int years) {
        this.userName = userName;
        this.userPass = userPass;
        this.academicStatus = academicStatus;
        this.years = years;
    }

    public boolean isLoggedIn() {
        return isLoggedIn;
    }

    public void setLoggedIn(boolean loggedIn) {
        isLoggedIn = loggedIn;
    }

    public int getYears() {
        return years;
    }

    public void setYears(int years) {
        this.years = years;
    }

    public String getAcademicStatus() {
        return academicStatus;
    }

    public void setAcademicStatus(String academicStatus) {
        this.academicStatus = academicStatus;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserPass() {
        return userPass;
    }

    public void setUserPass(String userPass) {
        this.userPass = userPass;
    }


    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Client client = (Client) o;
        return Objects.equals(userName, client.userName) && Objects.equals(userPass, client.userPass);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userName, userPass);
    }
}
