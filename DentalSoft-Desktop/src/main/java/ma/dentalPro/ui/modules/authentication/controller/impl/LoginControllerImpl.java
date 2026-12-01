package ma.dentalPro.ui.modules.authentication.controller.impl;

import ma.dentalPro.cabinet.dto.*;
import ma.dentalPro.cabinet.repository.*;
import ma.dentalPro.cabinet.service.*;
import ma.dentalPro.cabinet.ui.*;

import lombok.Getter;
import lombok.Setter;
import ma.dentalPro.dto.security.authentication.AuthRequest;
import ma.dentalPro.dto.security.authentication.AuthResult;
import ma.dentalPro.dto.security.authentication.UserPrincipal;
import ma.dentalPro.service.security.authentication.api.AuthService;
import ma.dentalPro.shared.consoleLog.ConsoleLogger;
import ma.dentalPro.ui.modules.authentication.controller.api.LoginController;
import ma.dentalPro.ui.modules.authentication.view.LoginUI;
import ma.dentalPro.ui.modules.patient.controller.api.PatientController;
import ma.dentalPro.ui.view.palette.alert.Alert;


@Getter @Setter
public class LoginControllerImpl implements LoginController {

   private final AuthService service;
   private final CabinetService cabinetService;

   private LoginUI view;

    public LoginControllerImpl(AuthService service, CabinetService cabinetService) {
        this.service = service;
        this.cabinetService = cabinetService;
    }

    @Override
    public void showLoginView() {
        ConsoleLogger.info("Call for Login View...");

        if (view == null || !view.isDisplayable()) view = new LoginUI(this);
        view.clearErrors();
        view.setVisible(true);
    }

    @Override
    public void onLoginRequested(String login, String password) {

        String lg = (login == null) ? "" : login.trim();
        String pw = (password == null) ? "" : password;

        AuthResult result;
        try{result=DatabaseTask.run(view,"Connexion",()->service.authenticate(new AuthRequest(lg,pw)));}
        catch(Exception e){view.showGlobalError("Connexion impossible. Vérifiez MySQL puis réessayez.");return;}

        // 1 - erreurs de validation (formulaire)
        if (!result.getFieldErrors().isEmpty()) {
            view.showFieldErrors(result.getFieldErrors());
            return;
        }

        // 2 - échec métier (user inexistant / mdp incorrect)
        if (!result.isSuccess() || result.getPrincipal() == null) {
            view.showGlobalError(result.getMessage());
            return;
        }

        // 3 - succès

        UserPrincipal principal = result.getPrincipal();

        view.rememberSuccessfulLogin(principal.login());
        Alert.success(view, "Bienvenue " + principal.nom());
        view.dispose();
        onLoginSuccess(principal);

    }

    @Override
    public void onCancelRequested() {
        if (Alert.confirm(view, "Voulez-vous quitter DentalPro ?")) view.dispose();
    }

    @Override
    public void onLoginSuccess(UserPrincipal principal) {

        ConsoleLogger.log("LOGIN SUCCESS: " + principal.nom() + " => [ username : " + principal.login() + " ]");
        try { new WorkspaceFrame(cabinetService,service,this::showLoginView).setVisible(true); }
        catch(Exception e){ service.logout(); Alert.error(null,e.getMessage()); showLoginView(); }

    }
}
