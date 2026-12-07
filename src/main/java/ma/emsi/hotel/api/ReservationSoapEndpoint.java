package ma.emsi.hotel.api;

import ma.emsi.hotel.domain.Reservation;
import ma.emsi.hotel.domain.ReservationService;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

import java.util.List;

@Endpoint
public class ReservationSoapEndpoint {

    private static final String NS = "http://emsi.ma/hotel/soap";

    private final ReservationService service;

    public ReservationSoapEndpoint(ReservationService service) {
        this.service = service;
    }

    @PayloadRoot(namespace = NS, localPart = "getReservationRequest")
    @ResponsePayload
    public GetReservationResponse get(@RequestPayload GetReservationRequest request) {
        GetReservationResponse response = new GetReservationResponse();
        response.setReservation(service.one(request.getId()));
        return response;
    }

    @PayloadRoot(namespace = NS, localPart = "listReservationsRequest")
    @ResponsePayload
    public ListReservationsResponse list(@RequestPayload ListReservationsRequest request) {
        ListReservationsResponse response = new ListReservationsResponse();
        List<Reservation> all = service.all();
        response.getReservation().addAll(all);
        return response;
    }

    @XmlRootElement(name = "getReservationRequest", namespace = NS)
    @XmlAccessorType(XmlAccessType.FIELD)
    public static class GetReservationRequest {
        @XmlElement(namespace = NS)
        private long id;

        public long getId() { return id; }
        public void setId(long id) { this.id = id; }
    }

    @XmlRootElement(name = "getReservationResponse", namespace = NS)
    @XmlAccessorType(XmlAccessType.FIELD)
    public static class GetReservationResponse {
        @XmlElement(namespace = NS)
        private Reservation reservation;

        public Reservation getReservation() { return reservation; }
        public void setReservation(Reservation reservation) { this.reservation = reservation; }
    }

    @XmlRootElement(name = "listReservationsRequest", namespace = NS)
    @XmlAccessorType(XmlAccessType.FIELD)
    public static class ListReservationsRequest {
        @XmlElement(namespace = NS)
        private String filter;

        public String getFilter() { return filter; }
        public void setFilter(String filter) { this.filter = filter; }
    }

    @XmlRootElement(name = "listReservationsResponse", namespace = NS)
    @XmlAccessorType(XmlAccessType.FIELD)
    public static class ListReservationsResponse {
        @XmlElement(name = "reservation", namespace = NS)
        private List<Reservation> reservation = new java.util.ArrayList<>();

        public List<Reservation> getReservation() { return reservation; }
        public void setReservation(List<Reservation> reservation) { this.reservation = reservation; }
    }
}