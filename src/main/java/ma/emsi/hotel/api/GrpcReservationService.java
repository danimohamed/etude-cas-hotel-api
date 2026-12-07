package ma.emsi.hotel.api;

import io.grpc.stub.StreamObserver;
import ma.emsi.hotel.domain.Reservation;
import ma.emsi.hotel.domain.ReservationService;
import ma.emsi.hotel.proto.CreateReservationRequest;
import ma.emsi.hotel.proto.Empty;
import ma.emsi.hotel.proto.ReservationList;
import ma.emsi.hotel.proto.ReservationReply;
import ma.emsi.hotel.proto.ReservationRequest;
import ma.emsi.hotel.proto.ReservationServiceGrpc;
import net.devh.boot.grpc.server.service.GrpcService;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.util.List;

@GrpcService
public class GrpcReservationService extends ReservationServiceGrpc.ReservationServiceImplBase {

    @Autowired
    private ReservationService service;

    private ReservationReply toReply(Reservation r) {
        return ReservationReply.newBuilder()
                .setId(r.getId())
                .setClientNom(r.getClientNom())
                .setChambre(r.getChambre())
                .setDateArrivee(r.getDateArrivee() == null ? "" : r.getDateArrivee().toString())
                .setDateDepart(r.getDateDepart() == null ? "" : r.getDateDepart().toString())
                .setPersonnes(r.getPersonnes())
                .build();
    }

    @Override
    public void getReservation(ReservationRequest request, StreamObserver<ReservationReply> observer) {
        observer.onNext(toReply(service.one(request.getId())));
        observer.onCompleted();
    }

    @Override
    public void listReservations(Empty request, StreamObserver<ReservationList> observer) {
        List<Reservation> all = service.all();
        ReservationList.Builder builder = ReservationList.newBuilder();
        all.forEach(r -> builder.addReservations(toReply(r)));
        observer.onNext(builder.build());
        observer.onCompleted();
    }

    @Override
    public void createReservation(CreateReservationRequest request, StreamObserver<ReservationReply> observer) {
        Reservation r = service.create(new Reservation(
                request.getClientNom(),
                request.getChambre(),
                request.getDateArrivee().isEmpty() ? LocalDate.now() : LocalDate.parse(request.getDateArrivee()),
                request.getDateDepart().isEmpty() ? LocalDate.now().plusDays(2) : LocalDate.parse(request.getDateDepart()),
                request.getPersonnes()));
        observer.onNext(toReply(r));
        observer.onCompleted();
    }
}