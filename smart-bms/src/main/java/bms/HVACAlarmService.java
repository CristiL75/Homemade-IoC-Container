package bms;

import ioc.*;
import java.util.*;

@Component
public class HVACAlarmService implements AlarmService {
    public List<String> evaluate(Reading r) {
        List<String> alarms = new ArrayList<>();
        if (r.supply() > r.targetTemp() + 5) alarms.add("High temperature");
        if (r.supply() < r.targetTemp() - 5) alarms.add("Low temperature");
        if (r.ductPressure() > r.targetPressure() + 100) alarms.add("High duct pressure");
        if (r.filterDrop() > 200) alarms.add("Dirty filter");
        if (!r.supplyFan() || !r.exhaustFan()) alarms.add("Fan failure");
        return alarms;
    }
}
