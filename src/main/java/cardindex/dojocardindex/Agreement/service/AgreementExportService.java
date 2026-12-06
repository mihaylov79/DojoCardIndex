package cardindex.dojocardindex.Agreement.service;

import cardindex.dojocardindex.Agreement.model.Agreement;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.UUID;

@Service
public class AgreementExportService {

    private final AgreementService agreementService;
    private final SpringTemplateEngine templateEngine;

    @Autowired
    public AgreementExportService(AgreementService agreementService, SpringTemplateEngine templateEngine) {
        this.agreementService = agreementService;
        this.templateEngine = templateEngine;
    }

    public void exportAgreementPDF(UUID agreementId, HttpServletResponse response) {
        Agreement agreement = agreementService.getAgreementById(agreementId);
        try {
            Context context = new Context();
            context.setVariable("agreement", agreement);
            context.setVariable("formattedContent", formatAgreementContent(agreement.getContent()));

            String html = templateEngine.process("agreement-pdf", context);

            try (ByteArrayOutputStream pdfOutput = new ByteArrayOutputStream()) {
                PdfRendererBuilder builder = new PdfRendererBuilder();
                builder.useFont(() -> getClass().getClassLoader().getResourceAsStream("fonts/Ubuntu-Regular.ttf"), "Ubuntu");
                builder.withHtmlContent(html, "https://dragon-dojo.azurewebsites.net/");
                builder.toStream(pdfOutput);
                builder.run();

                response.setContentType("application/pdf");
                response.setHeader("Content-Disposition", "attachment; filename=agreement-" + agreementId + ".pdf");
                try (OutputStream responseOutput = response.getOutputStream()) {
                    pdfOutput.writeTo(responseOutput);
                    responseOutput.flush();
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Неуспешно генериране на PDF файла!", e);
        } catch (Exception e) {
            throw new RuntimeException("Грешка при генериране на PDF файла!", e);
        }

    }

    private String formatAgreementContent(String content) {
        if (content == null) {
            return "";
        }

        return content
                .replace("<hr>", "<br/><br/>")
                .replace("\r\n", "<br/>")
                .replace("\n", "<br/>")
                .replace("\r", "<br/>");
    }
}
