package bms;

import ioc.*;
import java.util.List;

public interface AlarmService { List<String> evaluate(Reading reading); }
