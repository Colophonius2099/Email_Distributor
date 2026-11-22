package MailList;

import Configurations.SpecialRules;
import Filter.FilterHelper;
import ScoregDataSctructure.ScoregMemberComplete;
import lombok.Getter;

import java.util.*;

public class MailList {

    @Getter
    private final String name;
    private final FilterHelper.Distributor distributor;
    private final List<String> mailList;
    private final List<String> authorisations;
    private final SpecialRules specialRulesList;

    public MailList(List<ScoregMemberComplete> memberCompletes, FilterHelper.Distributor distributor) {
        this.distributor = distributor;
        this.specialRulesList = SpecialRules.GET_INSTANCE();
        this.name = distributor.name();
        this.mailList = new ArrayList<>();
        this.authorisations = new ArrayList<>();

        FilterHelper filterHelper = new FilterHelper();
        List<ScoregMemberComplete> filtered = filterHelper.filterList(memberCompletes, distributor);
        filtered.forEach(s ->
                s.getRelevantEmails(filterHelper.isTeilnehmer(s)).forEach(this::addToMailList)
        );
        specialRulesList.getWhiteListMap().get(distributor).forEach(s -> mailList.add(s));
        mailList.stream().filter(specialRulesList.filterBlacklisted(distributor));


        List<ScoregMemberComplete> authorisationFiltered = filterHelper.filterListForAuthorization(memberCompletes, distributor);
        authorisationFiltered.forEach(s ->
                s.getRelevantEmails(filterHelper.isTeilnehmer(s)).forEach(this::addToAuthorisations)
        );
        specialRulesList.getSpecialAuthorisationsListMap().get(distributor).forEach(s -> authorisations.add(s));
        authorisations.stream().filter(specialRulesList.filterBlacklisted(distributor));
    }

    private void addToMailList(String emailAddress) {
        if (!mailList.contains(emailAddress)) mailList.add(emailAddress);
    }

    private void addToAuthorisations(String emailAddress) {
        if (!authorisations.contains(emailAddress)) authorisations.add(emailAddress);
    }

    private String generateDiscription(FilterHelper.Distributor distributor) {
        return switch (distributor) {
            case WiWoe, GuSp, CaEx, RaRo -> "Schickt aus an alle " + distributor.name();
            case Gruppe -> "Schickt aus an alle Gruppenmitglieder";
            case ScoutFix -> "Schickt aus an alle für Scout Fix relevante";
            case Gruppenrat -> "Schickt aus an alle GruppenratteilnehmerInnen";
            case Leiter -> "Schickt an aktive Leiter";
            case Elternrat -> "Schickt an den Elternrat aus";
        };
    }

    public Map<String, Object> toJsonObject(){
        Map<String, Object> listDetails = new HashMap<>();

        listDetails.put("description", generateDiscription(distributor));
        listDetails.put("name",name);
        listDetails.put("allowed_senders", authorisations);
        listDetails.put("recipients", mailList);

        return listDetails;
    }
}
