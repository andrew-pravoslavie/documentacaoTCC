package br.edu.securedesk.core.adapter.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Controller das páginas públicas de documentos legais: Termos de Uso e Política de Privacidade.
 * Versão, data de vigência e canal de contato vêm de propriedades para que uma nova versão dos
 * documentos seja publicada sem alterar os templates.
 */
@Controller
public class LegalController {

    private final String versao;
    private final String dataVigencia;
    private final String contatoEmail;

    public LegalController(@Value("${securedesk.legal.versao:0.1}") String versao,
                           @Value("${securedesk.legal.data-vigencia:16/11/2026}") String dataVigencia,
                           @Value("${securedesk.legal.contato-email:}") String contatoEmail) {
        this.versao = versao;
        this.dataVigencia = dataVigencia;
        this.contatoEmail = contatoEmail == null || contatoEmail.isBlank() ? null : contatoEmail.trim();
    }

    @ModelAttribute
    public void popularMetadados(Model model) {
        model.addAttribute("legalVersao", versao);
        model.addAttribute("legalDataVigencia", dataVigencia);
        model.addAttribute("legalContatoEmail", contatoEmail);
    }

    @GetMapping("/termos")
    public String termosDeUso() {
        return "core/termos";
    }

    @GetMapping("/privacidade")
    public String politicaDePrivacidade() {
        return "core/privacidade";
    }
}
