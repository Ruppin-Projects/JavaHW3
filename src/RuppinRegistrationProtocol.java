public class RuppinRegistrationProtocol {
    public static final int PORT = 4445;

    public enum States {
        WAITING, WAITING_CHOICE,

        REG_USERNAME, REG_PASS, REG_STATUS, REG_YEARS,

        LOGIN_USERNAME, LOGIN_PASS,

        JUST_AUTHENTICATED,
        ASK_UPDATE_USERNAME, UPDATE_USERNAME,
        ASK_UPDATE_PASS, UPDATE_PASS,
        ASK_UPDATE_YEARS, UPDATE_YEARS,

        DONE
    }

    private final String FinalMessage = "Nothing else to do. Exiting.";

    /* LOCAL STATE */
    private States state = States.WAITING;
    private Client user;
    private final ClientManager clientManager;

    /* CONSTRUCTOR */
    public RuppinRegistrationProtocol(ClientManager clientManager) {
        this.clientManager = clientManager;
        this.user = new Client();
    }

    public boolean isDone() {
        return state == States.DONE;
    }

    /* PROCESS INPUT */
    public String processInput(String theInput) {
        String theOutput = null;
        switch (state) {
            case WAITING:
                state = States.WAITING_CHOICE;
                theOutput = "Do you want to register? (yes/no)";
                break;

            case WAITING_CHOICE:
                if (theInput.equalsIgnoreCase("yes")) {
                    state = States.REG_USERNAME;
                    theOutput = "Enter a username:";
                } else {
                    state = States.LOGIN_USERNAME;
                    theOutput = "Username:";
                }
                break;

            /* ================= REGISTRATION ================= */
            case REG_USERNAME:
                if (clientManager.isUsernameAvailable(theInput)) {
                    // TODO: store username on user
                    theOutput = "Checking name...\nOK. Enter a strong password:";
                    state = States.REG_PASS;
                } else {
                    theOutput = "Name not OK. Username exists. Choose a different name:";
                }
                break;

            case REG_PASS:
                if (clientManager.isStrongPassword(theInput)) {
                    // TODO: store password on user (note: Client may need setUserPass)
                    theOutput = "Password accepted.\nWhat is your academic status? (student/teacher/other)";
                    state = States.REG_STATUS;
                } else {
                    // TODO: set invalid password response
                }
                break;

            case REG_STATUS:
                if (clientManager.isValidAcademicStatus(theInput)) {
                    // TODO: store academic status on user
                    theOutput = "How many years have you been at Ruppin?";
                    state = States.REG_YEARS;
                } else {
                    // TODO: set invalid status response
                }
                break;

            case REG_YEARS:
                Integer regYears = Utils.tryParseInt(theInput);
                if (regYears != null && clientManager.isValidYears(regYears)) {
                    // TODO: store years on user
                    if (clientManager.registerClient(user)) {
                        theOutput = "Registration complete.";
                        state = States.DONE;
                    } else {
                        theOutput = "Name not OK. Username exists. Choose a different name:";
                        state = States.REG_USERNAME;
                    }
                } else {
                    // TODO: set invalid years response
                }
                break;

            /* ================= LOGIN ================= */
            case LOGIN_USERNAME:
                // TODO: store attempted username (e.g., user.setUserName(theInput))
                theOutput = "Password:";
                state = States.LOGIN_PASS;
                break;

            case LOGIN_PASS:
                Client authenticated = clientManager.authenticate(user.getUserName(), theInput);
                if (authenticated != null) {
                    user = authenticated;
                    theOutput = "Welcome back, " + user.getUserName() + "."
                            + "\nLast time you defined yourself as " + user.getAcademicStatus()
                            + " for " + user.getYears() + " years."
                            + "\nDo you want to update your information? (yes/no)";
                    state = States.JUST_AUTHENTICATED;
                } else {
                    // TODO: handle invalid credentials (e.g., prompt again or disconnect)
                }
                break;

            /* ================= UPDATE FLOW ================= */
            case JUST_AUTHENTICATED:
                if (theInput.equalsIgnoreCase("yes")) {
                    theOutput = "Do you want to change your username? (yes/no)";
                    state = States.ASK_UPDATE_USERNAME;
                } else {
                    theOutput = FinalMessage;
                    state = States.DONE;
                }
                break;

            case ASK_UPDATE_USERNAME:
                if (theInput.equalsIgnoreCase("yes")) {
                    theOutput = "Enter new username:";
                    state = States.UPDATE_USERNAME;
                } else {
                    theOutput = "Do you want to change your password? (yes/no)";
                    state = States.ASK_UPDATE_PASS;
                }
                break;

            case UPDATE_USERNAME:
                if (clientManager.updateUsername(user, theInput)) {
                    theOutput = "Username updated successfully.\nDo you want to change your password? (yes/no)";
                    state = States.ASK_UPDATE_PASS;
                } else {
                    theOutput = "Name not OK. Username exists. Choose a different name:";
                }
                break;

            case ASK_UPDATE_PASS:
                if (theInput.equalsIgnoreCase("yes")) {
                    theOutput = "Enter new password:";
                    state = States.UPDATE_PASS;
                } else {
                    theOutput = "Do you want to update your years of study? (yes/no)";
                    state = States.ASK_UPDATE_YEARS;
                }
                break;

            case UPDATE_PASS:
                if (clientManager.updatePassword(user, theInput)) {
                    theOutput = "Password updated successfully.\nDo you want to update your years of study? (yes/no)";
                    state = States.ASK_UPDATE_YEARS;
                } else {
                    // TODO: set invalid password response
                }
                break;

            case ASK_UPDATE_YEARS:
                if (theInput.equalsIgnoreCase("yes")) {
                    theOutput = "Enter number of years:";
                    state = States.UPDATE_YEARS;
                } else {
                    theOutput = "Thanks. Your information has been updated.";
                    state = States.DONE;
                }
                break;

            case UPDATE_YEARS:
                Integer newYears = Utils.tryParseInt(theInput);
                if (newYears != null && clientManager.updateYears(user, newYears)) {
                    theOutput = "Years of study updated successfully.\nThanks. Your information has been updated.";
                    state = States.DONE;
                } else {
                    // TODO: set invalid years response
                }
                break;

            case DONE:
                theOutput = FinalMessage;
                break;

            default:
                theOutput = "How did you get here?\nGo back and try again.";
                state = States.WAITING;
        }

        return theOutput;
    }
}
