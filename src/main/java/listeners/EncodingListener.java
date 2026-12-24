package listeners;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import java.nio.charset.StandardCharsets;

@WebListener
public class EncodingListener implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent event) {
        // Configure encoding here because Eclipse WTP fails to load the equivalent web.xml elements.
        ServletContext context = event.getServletContext();
        context.setRequestCharacterEncoding(StandardCharsets.UTF_8.name());
        context.setResponseCharacterEncoding(StandardCharsets.UTF_8.name());
    }
}
