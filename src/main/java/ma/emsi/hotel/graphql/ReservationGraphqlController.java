package ma.emsi.hotel.graphql;

import ma.emsi.hotel.domain.Reservation;
import ma.emsi.hotel.domain.ReservationService;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.time.LocalDate;
import java.util.List;

@Controller
public class ReservationGraphqlController {

    private final ReservationService service;

    public ReservationGraphqlController(ReservationService service) {
        this.service = service;
    }

    @QueryMapping
    public List<Reservation> reservations() {
        return service.all();
    }

    @QueryMapping
    public Reservation reservation(@Argument Long id) {
        return service.one(id);
    }

    @MutationMapping
    public Reservation createReservation(@Argument String clientNom,
                                         @Argument String chambre,
                                         @Argument String dateArrivee,
                                         @Argument String dateDepart,
                                         @Argument int personnes) {
        return service.create(new Reservation(clientNom, chambre,
                dateArrivee == null ? LocalDate.now() : LocalDate.parse(dateArrivee),
                dateDepart == null ? LocalDate.now().plusDays(2) : LocalDate.parse(dateDepart),
                personnes));
    }

    @MutationMapping
    public Reservation updateReservation(@Argument Long id,
                                         @Argument String clientNom,
                                         @Argument String chambre,
                                         @Argument int personnes) {
        Reservation payload = new Reservation(clientNom, chambre, LocalDate.now(), LocalDate.now().plusDays(1), personnes);
        return service.update(id, payload);
    }

    @MutationMapping
    public boolean deleteReservation(@Argument Long id) {
        service.delete(id);
        return true;
    }
}