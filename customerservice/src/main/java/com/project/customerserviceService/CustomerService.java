package com.project.customerserviceService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestTemplate;

import com.project.customerservice.dto.BookSeatCDTO;
import com.project.customerservice.dto.BookSeatDTO;
import com.project.customerservice.dto.ConfirmTiketConsentDTO;
import com.project.customerservice.dto.CustomerDTO;
import com.project.customerservice.dto.MovieDTO;
import com.project.customerservice.dto.MovieResponseDTO;
import com.project.customerservice.dto.ResponseStructure;
import com.project.customerservice.dto.SeatCDTO;
import com.project.customerservice.dto.SeatResponseDTO;
import com.project.customerservice.dto.SelectSeatDTO;
import com.project.customerservice.dto.ShowDeetsCDTO;
import com.project.customerservice.dto.TheaterCDTO;
import com.project.customerservice.dto.TheaterreponseDTO;
import com.project.customerservice.dto.TicketResponseDTO;
import com.project.customerserviceEntity.Customer;
import com.project.customerserviceEntity.Ticket;
import com.project.customerserviceException.CustomerAlreadyExistContactException;
import com.project.customerserviceException.CustomerNotFoundException;
import com.project.customerserviceException.SeatNotFoundException;
import com.project.customerserviceException.TickitNotFoundException;
import com.project.customerserviceRepository.CustomerRepository;
import com.project.customerserviceRepository.TicketRepository;

@Service
public class CustomerService {

	@Autowired
	private CustomerRepository custrepo;


	public ResponseEntity<ResponseStructure<Customer>> CreateCustomeracct(CustomerDTO cdto) {
		Optional<Customer> cusoptn = custrepo.findByPhone(cdto.getPhone());
		ResponseStructure<Customer> crs = new ResponseStructure<Customer>();
		if (cusoptn.isPresent()) {
			throw new CustomerAlreadyExistContactException();
		}
		Customer cust = new Customer();
		cust.setName(cdto.getName());
		cust.setPhone(cdto.getPhone());
		cust.setAge(cdto.getAge());
		cust.setEmail(cdto.getEmail());
		cust.setGender(cdto.getGender());

		Customer savecust = custrepo.save(cust);

		crs.setStatuscode(HttpStatus.CREATED.value());
		crs.setMesaage("account created succesfully");
		crs.setData(savecust);
		return new ResponseEntity<ResponseStructure<Customer>>(crs, HttpStatus.CREATED);
	}

	public ResponseEntity<ResponseStructure<Customer>> FindCustomer(Long id) {

		Optional<Customer> cusoptn = custrepo.findById(id);
		ResponseStructure<Customer> crs = new ResponseStructure<Customer>();
		if (cusoptn.isPresent()) {
			Customer cust = cusoptn.get();
			System.out.println("customer deets are" + cust);
			crs.setStatuscode(HttpStatus.FOUND.value());
			crs.setMesaage("customer is found");
			crs.setData(cust);
			return new ResponseEntity<ResponseStructure<Customer>>(crs, HttpStatus.FOUND);

		}
		throw new CustomerNotFoundException();

	}

	public ResponseEntity<ResponseStructure<Customer>> deleteCustomer(long id) {
		Customer custmer = custrepo.findById(id).orElseThrow(() -> new CustomerNotFoundException());
		ResponseStructure<Customer> crs = new ResponseStructure<Customer>();
		custrepo.delete(custmer);
		crs.setStatuscode(HttpStatus.CREATED.value());
		crs.setMesaage("customer account " + id + " deleted successfulluy");
		crs.setData(null);
		return new ResponseEntity<ResponseStructure<Customer>>(crs, HttpStatus.FOUND);
	}

	public ResponseEntity<ResponseStructure<List<Customer>>> getAllCustomerDeets() {
		List<Customer> customers = custrepo.findAll();
		ResponseStructure<List<Customer>> crs = new ResponseStructure<List<Customer>>();
		System.out.println("movie:" + customers);
		crs.setStatuscode(HttpStatus.CREATED.value());
		crs.setMesaage("customers details are: ");
		crs.setData(customers);
		return new ResponseEntity<ResponseStructure<List<Customer>>>(crs, HttpStatus.FOUND);

	}

	public void selectSeats(SelectSeatDTO ssdto) {
		Customer cust = custrepo.findById(ssdto.getCustomerid()).orElseThrow(() -> new CustomerNotFoundException());

		// return ResponseEntity<ResponseStructure<Customer>>();

	}

	@Autowired
	private RestTemplate restemplete;

//	public Object findMovie(String title) {
//		String url="http://localhost:8080/theater/findMovie?title="+title;
//		System.out.println(url);
//		Object obj= restemplete.getForObject(url,Object.class);
//		return obj;
//		
//	
//	} 

//	public MovieDTO findMovie(String title) {
//		String url="http://localhost:8080/theater/findMovie?title="+title;
//		System.out.println(url);
//		MovieDTO obj= restemplete.getForObject(url,MovieDTO.class);
//		return obj;
//		
//		
//	}
	public MovieDTO findMovie(String title) {

		String url = "http://localhost:8080/theater/findMovie?title=" + title;

		MovieResponseDTO response = restemplete.getForObject(url, MovieResponseDTO.class);

		if (response.getData() == null) {
			throw new RuntimeException("Movie not found");
		}

		return response.getData();
	}

//	public Object  findMoviesInTheater(String title, String language,String date) {
//		
//		String url="http://localhost:8080/theater/buyTicets?title="+title+"&language="+language+"&date="+date;
//		System.out.println(url);
//		Object obj= restemplete.getForObject(url,Object.class);
//		return obj;
//	
//	}

	public List<TheaterCDTO> findMoviesInTheater(String title, String language, String date) {

		String url = "http://localhost:8080/theater/buyTicets?title=" + title + "&language=" + language + "&date="
				+ date;

		TheaterreponseDTO resp = restemplete.getForObject(url, TheaterreponseDTO.class);

		if (resp == null || resp.getData() == null || resp.getData().isEmpty()) {
			throw new RuntimeException("theater not found");
		}

		return resp.getData();
	}

//	public Object  selectSeatbyshowid(int showid) {
//		
//		String url="http://localhost:8080/theater/selectSeat?showid="+showid;
//		System.out.println(url);
//		Object obj= restemplete.getForObject(url,Object.class);
//		return obj;
//	
//	}

//	

	public List<SeatCDTO> selectSeatbyshowid(int showid) {

		String url = "http://localhost:8080/theater/selectSeat?showid=" + showid;

		SeatResponseDTO resp = restemplete.getForObject(url, SeatResponseDTO.class);

		if (resp == null || resp.getData() == null) {
			throw new SeatNotFoundException();
		}

		List<SeatCDTO> seats = resp.getData();

		if (seats.isEmpty()) {
			throw new SeatNotFoundException();
		}

		return seats;
	}

//	public Object bookSeats(BookSeatCDTO bscdto) {
//		
//		
//		    String url ="http://localhost:8080/theater/bookSeats";
//		    BookSeatCDTO cdto = new BookSeatCDTO();
//		    cdto.setCustomerid(bscdto.getCustomerid());
//		    cdto.setShowid(bscdto.getShowid());
//		    cdto.setSeats(bscdto.getSeats());
//		    Object obj = restemplete.postForObject( url,cdto,Object.class );
//		    return obj;
//		}
//	

//	public String bookSeats(BookSeatCDTO bscdto) {
//		System.out.println("Customer ID received: " + bscdto.getCustomerid());
//
//    Customer customer = custrepo.findById(bscdto.getCustomerid()).orElseThrow(() -> new CustomerNotFoundException());
//
//	    String url = "http://localhost:8080/theater/bookSeats";
//
//	    BookSeatDTO cdto = new BookSeatDTO();
//	    cdto.setShowid(bscdto.getShowid());
//	    cdto.setSeats(bscdto.getSeats());
//
//	    String response = restemplete.postForObject( url, cdto,String.class);
//	    return response;
//	}
//		    
	@Autowired
	private TicketRepository ticketrepo;

	public String bookSeats(BookSeatCDTO bscdto) {
	    Customer customer = custrepo.findById(bscdto.getCustomerid()) .orElseThrow(() -> new CustomerNotFoundException());

	    String bookingUrl = "http://localhost:8080/theater/bookSeats";

	    BookSeatDTO cdto = new BookSeatDTO();

	    cdto.setCustomerid(bscdto.getCustomerid());
	    cdto.setShowid(bscdto.getShowid());
	    cdto.setSeats(bscdto.getSeats());

	    String response = restemplete.postForObject( bookingUrl, cdto, String.class );

	    if (response == null) {
	        throw new RuntimeException("Seat booking failed");
	    }
	    return "Seats frozen successfully for 5 minutes!"
	            + " | Customer: " + customer.getName()
	            + " | Show ID: " + bscdto.getShowid()
	            + " | Seats: " + bscdto.getSeats();
	}
     
	
	
	
	

	public ConfirmTiketConsentDTO prebookingTiketdeets(BookSeatCDTO dto) {
		 Customer customer = custrepo.findById(dto.getCustomerid()) .orElseThrow(() -> new CustomerNotFoundException());

	    String url = "http://localhost:8080/theater/confirmBooking";
;

	    BookSeatDTO cdto = new BookSeatDTO();

	    cdto.setCustomerid(dto.getCustomerid());
	    cdto.setShowid(dto.getShowid());
	    cdto.setSeats(dto.getSeats());

	    ConfirmTiketConsentDTO response =restemplete.postForObject(url,cdto,ConfirmTiketConsentDTO.class);
	    response.setCustomername(customer.getName());

	    return response;
	}
	
	@Transactional
	public Ticket confirmBooking(BookSeatCDTO dto) {


		    // 1. Get pre-booking details
		    ConfirmTiketConsentDTO consent = prebookingTiketdeets(dto);

		    // 2. Dummy payment
		    boolean paymentStatus = true;

		    if (!paymentStatus) {
		        throw new RuntimeException("Payment failed");
		    }

		    // 3. Call TheaterService for final confirmation
		    String url = "http://localhost:8080/theater/confirmBooking";

		    BookSeatDTO bookdto = new BookSeatDTO();

		    bookdto.setCustomerid(dto.getCustomerid());
		    bookdto.setShowid(dto.getShowid());
		    bookdto.setSeats(dto.getSeats());
		    bookdto.setPaymentSuccess(true);

		    System.out.println("Sending payment status: "  + bookdto.isPaymentSuccess());

		    ConfirmTiketConsentDTO response =restemplete.postForObject( url, bookdto, ConfirmTiketConsentDTO.class);

		    if (response == null) {
		        throw new RuntimeException("Seat confirmation failed");
		    }

		    // 4. Find customer
		    Customer customer = custrepo.findById(dto.getCustomerid())
		            .orElseThrow(() -> new CustomerNotFoundException());

		    // 5. Generate ticket
		    Ticket ticket = new Ticket();

		    ticket.setCustomer(customer);
		    ticket.setUsername(customer.getName());
		    ticket.setMovieName(consent.getMovieName());
		    ticket.setDate(consent.getDate());
		    ticket.setShowTime(consent.getTime());
		    ticket.setLanguage(consent.getLanguage());
		    ticket.setSeats(consent.getSeats());
		    ticket.setStatus("Booked");
		    ticket.setScreenno(consent.getScreenNo());
		    ticket.setTotalAmount(consent.getTicketPrice());
		    ticket.setTheatreName(consent.getTheatreName());
		    ticket.setBookingDate(LocalDateTime.now());
		    return ticketrepo.save(ticket);
	
	}

	public ResponseEntity<ResponseStructure<List<Ticket>>> getTiketHistory(long customerid)
	{
		
		 Customer customer = custrepo.findById(customerid) .orElseThrow(() -> new CustomerNotFoundException());
		  List<Ticket> tickets = ticketrepo.findByCustomer(customer);
		 
		 ResponseStructure<List<Ticket>> trs = new ResponseStructure<>();

			trs.setStatuscode(HttpStatus.OK.value());
			trs.setMesaage("Ticket history details of cutomer fetched successfully");
			trs.setData(tickets);

			return new ResponseEntity<ResponseStructure<List<Ticket>>>(trs, HttpStatus.OK);
		 
		 
	}
	
	
	public ResponseEntity<ResponseStructure<Ticket>> findTicketById(long ticketid) {

		Ticket ticket = ticketrepo.findById(ticketid).orElseThrow(() -> new TickitNotFoundException());

		ResponseStructure<Ticket> trs = new ResponseStructure<>();

		trs.setStatuscode(HttpStatus.OK.value());
		trs.setMesaage("Ticket details fetched successfully");
		trs.setData(ticket);

		return new ResponseEntity<ResponseStructure<Ticket>>(trs, HttpStatus.OK);

	}

	public ResponseEntity<ResponseStructure<List<Ticket>>> getUpcommingbookedMovies(long customerid) {
		 Customer customer = custrepo.findById(customerid) .orElseThrow(() -> new CustomerNotFoundException());
		  List<Ticket> tickets = ticketrepo.findByCustomer(customer);

		    LocalDate today = LocalDate.now();

		    List<Ticket> upcomingTickets = new ArrayList<>();

		    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

		    for (Ticket ticket : tickets) {

		        LocalDate showDate = LocalDate.parse(ticket.getDate(), formatter);

		        if ((!showDate.isBefore(today))&&"Booked".equalsIgnoreCase(ticket.getStatus())) {

		            upcomingTickets.add(ticket);
		        }
		    }

		    ResponseStructure<List<Ticket>> trs = new ResponseStructure<>();

		    trs.setStatuscode(HttpStatus.OK.value());
		    trs.setMesaage("Upcoming booked movies fetched successfully");
		    trs.setData(upcomingTickets);

		    return new ResponseEntity<ResponseStructure<List<Ticket>>>(trs, HttpStatus.OK);
		}

	public Object getBookingStatus(long showid, List<String> seats)
	{
		
		  String url = "http://localhost:8080/theater/BookingStatus?showid="+showid+"&seats="+String.join("&seats=", seats);
		  Object obj=restemplete.getForObject(url,Object.class);
		  return obj;
		
	}

	public ResponseEntity<ResponseStructure<Ticket>> getCancelValidation(long tikitid) {
		Ticket ticket = ticketrepo.findById(tikitid).orElseThrow(() -> new TickitNotFoundException());
		
	    if (!"BOOKED".equalsIgnoreCase(ticket.getStatus()))
	    {
	        throw new RuntimeException("Ticket cannot be cancelled");
	    }

	    DateTimeFormatter formatter=DateTimeFormatter.ofPattern("dd-MM-yyyy H:mm");

	    LocalDateTime showDateTime = LocalDateTime.parse( ticket.getDate() + " " + ticket.getShowTime(),formatter);
	    LocalDateTime deadline = showDateTime.minusHours(2);
	    if (!LocalDateTime.now().isBefore(deadline)) {
	        throw new RuntimeException("Cancellation time limit exceeded");
	    }

	    ticket.setStatus("CANCELLED");
	    ticket.setRefundStatus("APPLICABLE");

	    ticketrepo.save(ticket);

	    ResponseStructure<Ticket> rs = new ResponseStructure<>();
	    rs.setStatuscode(HttpStatus.OK.value());
	    rs.setMesaage("Ticket cancelled successfully. Refund is applicable.");
	    rs.setData(ticket);
	    return new ResponseEntity<ResponseStructure<Ticket>>( rs, HttpStatus.OK);
		
	}

	public ResponseEntity<ResponseStructure<String>> getCancellationDetails(long ticketid) {
		 Ticket ticket = ticketrepo.findById(ticketid).orElseThrow(() -> new TickitNotFoundException());
		    String message;
		    if (!ticket.getStatus().equalsIgnoreCase("Booked")) {
		        message = "Cancellation not eligible. Ticket is not booked.";
		    }
		    else
		    {
		        DateTimeFormatter formatter=DateTimeFormatter.ofPattern("dd-MM-yyyy H:mm");
		        LocalDateTime showDateTime=LocalDateTime.parse(ticket.getDate()+" "+ticket.getShowTime(), formatter);
		        LocalDateTime cancellationDeadline=showDateTime.minusHours(2);

		        if (LocalDateTime.now().isBefore(cancellationDeadline))
		        {
		            message="Cancellation eligible. You can cancel this ticket.";
		        }
		        else
		        {
		           message="Cancellation not eligible. Less than 2 hours remaining for the show.";
		        }
		    }

		    ResponseStructure<String> rs = new ResponseStructure<>();
		    rs.setStatuscode(HttpStatus.OK.value());
		    rs.setMesaage("Cancellation eligibility checked successfully");
		    rs.setData(message);
		    return new ResponseEntity<ResponseStructure<String>>(rs, HttpStatus.OK);
	}

	public ResponseEntity<ResponseStructure<String>> getRefundStatus(long ticketid) {
		Ticket ticket = ticketrepo.findById(ticketid).orElseThrow(() -> new RuntimeException("Ticket not found"));
	    String refundStatus = ticket.getRefundStatus();
	    ResponseStructure<String> rs = new ResponseStructure<>();
	    rs.setStatuscode(HttpStatus.OK.value());
	    rs.setMesaage("Refund status fetched successfully");
	    rs.setData(refundStatus);
	    return new ResponseEntity<ResponseStructure<String>>(rs, HttpStatus.OK);
	}


	
	
	
	
	
		
		
		
	}
	
	
	
	
	
		

	
	
