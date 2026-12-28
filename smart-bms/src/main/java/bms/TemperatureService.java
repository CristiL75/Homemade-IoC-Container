package bms;

import ioc.*;
public interface TemperatureService {
    Reading sample(int cycle);
    String sources();
}
