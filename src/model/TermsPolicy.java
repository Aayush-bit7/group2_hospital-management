package model;

import java.time.LocalDate;

/**
 * One version of the terms and privacy policy.
 *
 * @author samyam
 */
public class TermsPolicy {

    private int policyId;
    private String version;
    private String termsText;
    private String privacyText;
    private LocalDate versionDate;

    public int getPolicyId() { return policyId; }
    public void setPolicyId(int policyId) { this.policyId = policyId; }

    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }

    public String getTermsText() { return termsText; }
    public void setTermsText(String termsText) { this.termsText = termsText; }

    public String getPrivacyText() { return privacyText; }
    public void setPrivacyText(String privacyText) { this.privacyText = privacyText; }

    public LocalDate getVersionDate() { return versionDate; }
    public void setVersionDate(LocalDate versionDate) { this.versionDate = versionDate; }
}
