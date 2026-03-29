module ru.podorozhnyk.cbr {
    requires java.xml;
    requires java.net.http;
    requires java.desktop;
    requires com.google.gson;

    exports ru.podorozhnyk.cbr.api.model;
    exports ru.podorozhnyk.cbr.app;
}