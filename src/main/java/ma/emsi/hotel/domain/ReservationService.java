package ma.emsi.hotel.domain;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReservationService {

    private final ReservationRepository repository;

    public ReservationService(ReservationRepository repository) {
        this.repository = repository;
    }

    public List<Reservation> all() {
        return repository.findAll();
    }

    public Reservation one(Long id) {
        return repository.findById(id).orElseThrow();
    }

    public Reservation create(Reservation reservation) {
        return repository.save(reservation);
    }

    public Reservation update(Long id, Reservation payload) {
        Reservation r = one(id);
        r.setClientNom(payload.getClientNom());
        r.setChambre(payload.getChambre());
        r.setDateArrivee(payload.getDateArrivee());
        r.setDateDepart(payload.getDateDepart());
        r.setPersonnes(payload.getPersonnes());
        return repository.save(r);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }
}