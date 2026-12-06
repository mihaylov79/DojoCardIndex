package cardindex.dojocardindex.web;


import cardindex.dojocardindex.Agreement.model.Agreement;
import cardindex.dojocardindex.Agreement.service.AgreementExportService;
import cardindex.dojocardindex.Agreement.service.AgreementService;
import cardindex.dojocardindex.User.service.UserService;
import cardindex.dojocardindex.web.dto.AgreementRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/agreements")
public class AgreementController {
    
    private final AgreementService agreementService;
    private final UserService userService;
    private final AgreementExportService agreementExportService;

    @Autowired
    public AgreementController(AgreementService agreementService, UserService userService, AgreementExportService agreementExportService) {
        this.agreementService = agreementService;
        this.userService = userService;
        this.agreementExportService = agreementExportService;
    }

    @GetMapping("/show-all")
    public ModelAndView getAllAgreements(){
        List<Agreement> agreements = agreementService.getAllAgreements();

        ModelAndView modelAndView = new ModelAndView("agreements");
        modelAndView.addObject("agreements", agreements);
        return modelAndView;
    }

    @PreAuthorize("hasAnyRole('TRAINER', 'ADMIN')")
    @GetMapping("/create/new")
    public ModelAndView getAgreementCreatePage(){

        ModelAndView modelAndView = new ModelAndView("create-agreement");
        modelAndView.addObject("agreementRequest", new AgreementRequest());

        return modelAndView;
    }

    @PreAuthorize("hasAnyRole('TRAINER', 'ADMIN')")
    @PostMapping("/create/new")
    public ModelAndView createAgreement(@Valid AgreementRequest agreementRequest,
                                        BindingResult result){

        if (result.hasErrors()){
            return new ModelAndView("create-agreement");
        }
        agreementService.createAgreement(agreementRequest);
        return new ModelAndView("redirect:/agreements/show-all");

    }

    @PreAuthorize("hasAnyRole('ADMIN','TRAINER')")
    @PostMapping("/publish/{agreementId}")
    public String publishAgreement(@PathVariable UUID agreementId){
        agreementService.publishNewAgreement(agreementId);

        return "redirect:/agreements/show-all";
    }

    @GetMapping("/details/{agreementId}")
    public ModelAndView checkAgreementDetails(@PathVariable UUID agreementId) {

        Agreement agreement = agreementService.getAgreementById(agreementId);
        ModelAndView modelAndView = new ModelAndView("agreement-details");
        modelAndView.addObject("agreement", agreement);

        return modelAndView;
    }

    @GetMapping("/export/pdf/{agreementId}")
    public void exportAgreement(@PathVariable UUID agreementId, HttpServletResponse response) {

        agreementExportService.exportAgreementPDF(agreementId, response);
    }


}
