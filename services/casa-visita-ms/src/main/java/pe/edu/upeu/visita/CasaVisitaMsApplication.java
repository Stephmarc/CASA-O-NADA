package pe.edu.upeu.visita;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class CasaVisitaMsApplication {

    public static void main(String[] args) {
        SpringApplication.run(CasaVisitaMsApplication.class, args);
    }
}
