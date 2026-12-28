package bms;

import ioc.*;
public interface CommunicationTransport { Reading fetch(String protocol, int cycle); }
