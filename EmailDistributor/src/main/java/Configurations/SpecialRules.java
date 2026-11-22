package Configurations;

import Filter.FilterHelper;
import Logger.MyLogger;
import jakarta.annotation.Nullable;
import lombok.Getter;
import org.json.JSONObject;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

public class SpecialRules {

    private MyLogger logger = new MyLogger("WhiteBlackList");
    private static SpecialRules specialRulesList = null;

    @Getter
    private final HashMap<FilterHelper.Distributor, List<String>> whiteListMap;
    @Getter
    private final HashMap<FilterHelper.Distributor, List<String>> blackListMap;
    @Getter
    private final HashMap<FilterHelper.Distributor, List<String>> specialAuthorisationsListMap;

    private SpecialRules() {
        Path filepath = ConfigReader.getInstance().getSpecialRulesFilePath();
        JSONObject root = null;
        try {
            String raw = Files.readString(filepath);
            root = new JSONObject(raw);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        whiteListMap = mapJson(root, "white_list");
        blackListMap = mapJson(root, "black_list");
        specialAuthorisationsListMap = mapJson(root, "special_authorisations");

        specialRulesList = this;
    }

    public static SpecialRules GET_INSTANCE() {
        if (Objects.isNull(specialRulesList)) {
            specialRulesList = new SpecialRules();
        }
        return specialRulesList;
    }

    private HashMap<FilterHelper.Distributor, List<String>> mapJson(@Nullable JSONObject root, String key) {
        HashMap<FilterHelper.Distributor, List<String>> map = new HashMap<>();
        if (Objects.nonNull(root)) {
            List<Object> listALL = root.getJSONObject(key)
                    .getJSONArray("all")
                    .toList();


            for (FilterHelper.Distributor distributor : FilterHelper.Distributor.values()) {
                List<Object> list = root.getJSONObject(key)
                        .getJSONArray(distributor.name().toLowerCase())
                        .toList();
                listALL.stream().filter(s -> !list.contains(s)).forEach(list::add);
                map.put(distributor, list.stream().map(Object::toString).toList());
            }

        } else {
            for (FilterHelper.Distributor distributor : FilterHelper.Distributor.values()) {
                map.put(distributor, new ArrayList<>());
            }
        }
        return map;
    }

    public Predicate<String> filterBlacklisted(FilterHelper.Distributor distributor) {
        return mail -> blackListMap.get(distributor).contains(mail);
    }
}
