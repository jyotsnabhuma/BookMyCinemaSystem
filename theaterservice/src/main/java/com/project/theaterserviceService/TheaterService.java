package com.project.theaterserviceService;

import java.time.Duration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.project.theaterservice.dto.BookSeatDTO;
import com.project.theaterservice.dto.BookingConfirmDTO;
import com.project.theaterservice.dto.ConfirmTiketConsentDTO;
import com.project.theaterservice.dto.CreateShowDTO;
import com.project.theaterservice.dto.ResponseStructure;
import com.project.theaterservice.dto.ShowDeetsDTO;
import com.project.theaterservice.dto.TheaterDTO;
import com.project.theaterservice.dto.UpdateTheaterDTO;
import com.project.theaterserviceEntity.Movie;
import com.project.theaterserviceEntity.Seat;
import com.project.theaterserviceEntity.Show;
import com.project.theaterserviceEntity.Theater;
import com.project.theaterserviceException.MovieNotFoundException;
import com.project.theaterserviceException.SeatsNotFoundException;
import com.project.theaterserviceException.ShowAlreadyExistbyMovieException;
import com.project.theaterserviceException.ShowNotFoundException;
import com.project.theaterserviceException.TheaterAlreadyExistContactException;
import com.project.theaterserviceException.TheaterNotFoundException;
import com.project.theaterserviceRepository.MovieRepository;
import com.project.theaterserviceRepository.SeatRepository;
import com.project.theaterserviceRepository.ShowRepository;
import com.project.theaterserviceRepository.TheaterRepository;

@Service
public class TheaterService {

	@Autowired
	private TheaterRepository tr;

	@Autowired
	private ShowRepository showrepo;

	@Autowired
	private MovieRepository movierepo;

	@Autowired
	private RedisTemplate<String, String> redisTemplate;

	public ResponseEntity<ResponseStructure<Theater>> createTheater(TheaterDTO dto) {
//	t.setName(t.getName());
//	t.setDescription(t.getDescription());
//	t.setContactnumber(t.getContactnumber());
//	t.setMailid(t.getMailid());
//	t.setTotalscreens(t.getTotalscreens());

//		Theater savetheater=tr.save(t);
//		return savetheater;

		Optional<Theater> theateroptn = tr.findByContactnumber(dto.getContactnum());
		ResponseStructure<Theater> rt = new ResponseStructure<Theater>();
		if (theateroptn.isPresent()) {
			throw new TheaterAlreadyExistContactException();
		}

		Theater newtheater = new Theater();
		newtheater.setName(dto.getName());
		newtheater.setDescription(dto.getDescription());
		newtheater.setContactnumber(dto.getContactnum());
		newtheater.setMailid(dto.getMailid());
		newtheater.setCity(dto.getCity());
		newtheater.setTotalscreens(dto.getTotalscreens());
		newtheater.setStatus("open");

//        if(tr.findById(t.getId()).isEmpty())	
//        {
//        	Theater theatersaved=tr.save(t);
//        	rt.setStatuscode(HttpStatus.CREATED.value());
//			rt.setMesaage("theater account created succfully");
//			rt.setData(theatersaved);
//			return new ResponseEntity<ResponseStructure<Theater>>(rt,HttpStatus.CREATED);
//		}
		Theater savetheater = tr.save(newtheater);

//      
		rt.setStatuscode(HttpStatus.CREATED.value());
		rt.setMesaage("theater account already created");
		rt.setData(savetheater);
		return new ResponseEntity<ResponseStructure<Theater>>(rt, HttpStatus.FOUND);

	}

	public ResponseEntity<ResponseStructure<Theater>> findTheater(Long id) {
		// public ResponseEntity<ResponseStructure<Theater>> findTheater(Theater dto) {
		// Optional<Theater> theater=tr.findByMail(dto.getMailid());

		Optional<Theater> theater = tr.findById(id);
		ResponseStructure<Theater> rt = new ResponseStructure<Theater>();

		if (theater.isPresent()) {
			Theater thr = theater.get();
			rt.setStatuscode(HttpStatus.FOUND.value());
			rt.setMesaage("Theater accout is found");
			rt.setData(thr);
			return new ResponseEntity<ResponseStructure<Theater>>(rt, HttpStatus.FOUND);
		} else {
			System.out.println("theater account not created");
			rt.setStatuscode(HttpStatus.NOT_FOUND.value());
			rt.setMesaage("theater account not found");
			rt.setData(null);
			return new ResponseEntity<ResponseStructure<Theater>>(rt, HttpStatus.NOT_FOUND);

		}

	}

	public ResponseEntity<ResponseStructure<Theater>> deleteTheater(Long id) {
		Optional<Theater> theateroptn = tr.findById(id);
		ResponseStructure<Theater> trs = new ResponseStructure<Theater>();
		if (theateroptn.isPresent()) {
			tr.delete(theateroptn.get());
			trs.setStatuscode(HttpStatus.CREATED.value());
			trs.setMesaage("movie with id" + id + "is deleted");
			trs.setData(null);
			return new ResponseEntity<ResponseStructure<Theater>>(trs, HttpStatus.FOUND);

		}

		throw new MovieNotFoundException();

	}

	public ResponseEntity<ResponseStructure<List<Movie>>> getAll() {

		List<Movie> movies = movierepo.findAll();
		ResponseStructure<List<Movie>> mrs = new ResponseStructure<List<Movie>>();
		// Movie mov=new Movie();
		System.out.println("movie:" + movies);
		mrs.setStatuscode(HttpStatus.CREATED.value());
		mrs.setMesaage("movies are all these");
		mrs.setData(movies);
		return new ResponseEntity<ResponseStructure<List<Movie>>>(mrs, HttpStatus.OK);

	}

	public ResponseEntity<ResponseStructure<Show>> createNewShow(CreateShowDTO sdto) {

		Optional<Show> showoptn = showrepo.findByMovie(sdto.getMovie());
		ResponseStructure<Show> rt = new ResponseStructure<Show>();
		if (showoptn.isPresent()) {
			throw new ShowAlreadyExistbyMovieException();
		}

		Show newshow = new Show();
		newshow.setTitle(sdto.getTitle());
		newshow.setDescription(sdto.getDescription());
		newshow.setMovie(sdto.getMovie());
		newshow.setDuration(sdto.getDuration());
		newshow.setDate(sdto.getDate());
		newshow.setTime(sdto.getTime());

		Show saveshow = showrepo.save(newshow);

		rt.setStatuscode(HttpStatus.CREATED.value());
		rt.setMesaage("show account  created");
		rt.setData(saveshow);
		return new ResponseEntity<ResponseStructure<Show>>(rt, HttpStatus.FOUND);

	}

	public ResponseEntity<ResponseStructure<Show>> createNewShow(long theaterid, CreateShowDTO cdto) {

		Theater th = tr.findById(theaterid).orElseThrow(() -> new TheaterNotFoundException());

		Movie movie = movierepo.findById(cdto.getMovieid()).orElseThrow(() -> new MovieNotFoundException());

		Optional<Show> showopt = showrepo.findByDateAndTimeAndScreennoAndTheater(cdto.getDate(), cdto.getTime(),
				cdto.getScreenno(), th);

		if (showopt.isPresent()) {

			throw new ShowAlreadyExistbyMovieException();
		}

		Show show = new Show();

		show.setTitle(cdto.getTitle());
		show.setDescription(cdto.getDescription());
		show.setDate(cdto.getDate());
		show.setTime(cdto.getTime());
		show.setLanguage(cdto.getLanguage());
		show.setDuration(cdto.getDuration());
		show.setScreenno(cdto.getScreenno());
		show.setMovie(cdto.getMovie());
		show.setSeatcapacity(cdto.getSeatcapacity());
		show.setPrice(cdto.getPrice());

		List<Seat> seats = new ArrayList<>();
		int seatcapcity = cdto.getSeatcapacity();
		int catagorycapacity = seatcapcity / 3;
		int rows = catagorycapacity / 10;

		char row = 'A';

		for (int catagory = 1; catagory <= 3; catagory++) {

			String catagoryName;
			int catagoryprice;

			if (catagory == 1) {
				catagoryName = "SILVER";
				catagoryprice = cdto.getPrice();

			} else if (catagory == 2) {
				catagoryName = "GOLD";
				catagoryprice = 2 * (cdto.getPrice());
			} else {
				catagoryName = "PLATINUM";
				catagoryprice = 3 * (cdto.getPrice());
			}

			for (int i = 1; i <= rows; i++) {

				for (int j = 1; j <= 10; j++) {

					Seat seat = new Seat();

					seat.setSeatno(row + String.valueOf(j));
					seat.setCatogory(catagoryName);
					seat.setStatus("AVAILABLE");
					seat.setCatagoryprice(catagoryprice);
					seat.setShow(show);
					seats.add(seat);
				}

				row++;
			}
		}

		show.setSeats(seats);

		// showrepo.save(show);

		show.setMovie(movie);
		show.setTheater(th);

		th.getAllplayingshows().add(show);

		showrepo.save(show);

		ResponseStructure<Show> rs = new ResponseStructure<>();

		rs.setStatuscode(HttpStatus.CREATED.value());
		rs.setMesaage("Show created successfully");
		rs.setData(show);

		return new ResponseEntity<>(rs, HttpStatus.CREATED);
	}

	public ResponseEntity<ResponseStructure<List<Show>>> getAllShows() {

		List<Show> shows = showrepo.findAll();
		ResponseStructure<List<Show>> srs = new ResponseStructure<List<Show>>();
		System.out.println("shows:" + shows);
		srs.setStatuscode(HttpStatus.CREATED.value());
		srs.setMesaage("shows are all these");
		srs.setData(shows);
		return new ResponseEntity<ResponseStructure<List<Show>>>(srs, HttpStatus.OK);

	}

	public ResponseEntity<ResponseStructure<List<Show>>> findShowsInTheater(long theaterid) {

		// Show sh = showrepo.findBy(theaterid).orElseThrow(() -> new
		// ShowNotFoundException());
		// Optional<Show> showoptn=showrepo.findById(theaterid);
		List<Show> shows = showrepo.findByTheaterId(theaterid);
		// List<Show> show=showrepo.findAll();
		ResponseStructure<List<Show>> srs = new ResponseStructure<List<Show>>();
		System.out.println("shows:" + shows);
		srs.setStatuscode(HttpStatus.CREATED.value());
		srs.setMesaage("shows are all these");
		srs.setData(shows);
		return new ResponseEntity<ResponseStructure<List<Show>>>(srs, HttpStatus.OK);

	}

	public ResponseEntity<ResponseStructure<Show>> findShow(long id) {

		Show show = showrepo.findById(id).orElseThrow(() -> new ShowNotFoundException());
		ResponseStructure<Show> rst = new ResponseStructure<Show>();

		// if(showoptn.isPresent()) {
		// Show thr=show.get();

		rst.setStatuscode(HttpStatus.FOUND.value());
		rst.setMesaage("Theater accout is found");
		rst.setData(show);
		return new ResponseEntity<ResponseStructure<Show>>(rst, HttpStatus.FOUND);
		// }
//       else
//       {
//		System.out.println("theater account not created");
//		rt.setStatuscode(HttpStatus.NOT_FOUND.value());
//		rt.setMesaage("theater account not found");
//		rt.setData(null);
//		return new ResponseEntity<ResponseStructure<Show>>(rt,HttpStatus.NOT_FOUND);
//	
	}

	public ResponseEntity<ResponseStructure<Show>> updateShow(Long id, CreateShowDTO cdto) {

		Show show = showrepo.findById(id).orElseThrow(() -> new ShowNotFoundException());

		show.setTitle(cdto.getTitle());
		 show.setDescription(cdto.getDescription());
		show.setDate(cdto.getDate());
		show.setTime(cdto.getTime());
		show.setLanguage(cdto.getLanguage());
		 show.setDuration(cdto.getDuration());
		show.setScreenno(cdto.getScreenno());
		show.setSeatcapacity(cdto.getSeatcapacity());
		show.setPrice(cdto.getPrice());

//    Movie movie = movierepo.findById(cdto.getMovieid()).orElseThrow(() -> new MovieNotFoundException());
//
//    show.setMovie(movie);

		showrepo.save(show);

		ResponseStructure<Show> rst = new ResponseStructure<>();

		rst.setStatuscode(HttpStatus.OK.value());
		rst.setMesaage("Show updated successfully");
		rst.setData(show);
		return new ResponseEntity<>(rst, HttpStatus.OK);
	}

	public ResponseEntity<ResponseStructure<Movie>> findMovie(String title) {
		Movie movies = movierepo.findByTitle(title).orElseThrow(() -> new MovieNotFoundException());
		ResponseStructure<Movie> rst = new ResponseStructure<Movie>();

		rst.setStatuscode(HttpStatus.FOUND.value());
		rst.setMesaage("Movies is found");
		rst.setData(movies);
		return new ResponseEntity<ResponseStructure<Movie>>(rst, HttpStatus.FOUND);

	}

	public ResponseEntity<ResponseStructure<List<Theater>>> findMoviesInTheater(String title, String language,
			String date) {

		// List<Theater> theaters =tr.findByTitleAndLanguageAndDate(title, language,
		// date);
		List<Theater> theaters = tr
				.findDistinctByAllplayingshows_Movie_TitleAndAllplayingshows_LanguageAndAllplayingshows_Date(title,
						language, date);
		if (theaters.isEmpty()) {

			throw new TheaterNotFoundException();
		}

		ResponseStructure<List<Theater>> trs = new ResponseStructure<>();

		trs.setStatuscode(HttpStatus.OK.value());
		trs.setMesaage("Theaters found successfully");
		trs.setData(theaters);
		return new ResponseEntity<ResponseStructure<List<Theater>>>(trs, HttpStatus.OK);
	}

	@Autowired
	private SeatRepository seatrepo;
//public ResponseEntity<ResponseStructure<List<Seat>>> selectSeatbyshowid(int showid) {
//	List<Seat> seats=seatrepo.findByShow_IdAndStatus(showid, "AVAILABLE");
//	List<Seat> seats1=seatrepo.findByShow_IdAndStatus(showid, "freez");
//	List<Seat> seats2=seatrepo.findByShow_IdAndStatus(showid, "booked");



//public ResponseEntity<ResponseStructure<Seat>> bookSeatbyselectingit(String title,String seatno) {
//	
//	//Seat seat=seatrepo.getBySeatno(seatno);
//	Show shw=showrepo.getByTitle(title);
//	 if (shw == null) {
//	        throw new ShowNotFoundException();
//	    }
//	Seat seet = seatrepo.findBySeatnoAndShow(seatno, shw);
//
//	if(seet==null) {
//		throw new SeatsNotFoundException();	
//	}
//	ResponseStructure<Seat> srs = new ResponseStructure<>();
//
//    srs.setStatuscode(HttpStatus.OK.value());
//    srs.setMesaage("Theaters found successfully");
//    srs.setData(seet);
//    return new ResponseEntity<ResponseStructure<Seat>>(srs, HttpStatus.OK);
//	
//	
//}

	public ResponseEntity<ResponseStructure<Seat>> bookSeatbyselectingit(long showid, String title, String seatno) {

		Show shw = showrepo.findById(showid).orElseThrow(() -> new ShowNotFoundException());

		Seat seat = seatrepo.findByShow_IdAndShowTitleAndSeatno(showid, title, seatno);

		if (seat == null) {
			throw new SeatsNotFoundException();
		}

		ResponseStructure<Seat> srs = new ResponseStructure<>();

		srs.setStatuscode(HttpStatus.OK.value());
		srs.setMesaage("Seat found successfully");
		srs.setData(seat);

		return new ResponseEntity<>(srs, HttpStatus.OK);
	}

//@Transactional
//public String bookSeats( BookSeatDTO bsdto) {
//	    List<Seat> seats =seatrepo.findByShow_IdAndSeatnoIn(bsdto.getShowid(),bsdto.getSeats() );
//
//	    if (seats.size() != bsdto.getSeats().size()) {
//	        throw new SeatsNotFoundException();
//	    }
//
//	    for (Seat seat : seats) {
//
//	        if (!seat.getStatus().equals("AVAILABLE")) {
//	            throw new RuntimeException("Seat " + seat.getSeatno() + " is already booked");
//	        }
//	    }
//	    for (Seat seat : seats) {
//	        seat.setStatus("freez");
//	    }
//	    seatrepo.saveAll(seats);
//	    
//	    
//	    return "Seats booked successfully";
//
//}

//@Transactional
//public BookSeatDTO bookSeats(BookSeatDTO bsdto) {
//
//    List<Seat> seats = seatrepo.findByShow_IdAndSeatnoIn(
//        bsdto.getShowid(),
//        bsdto.getSeats()
//    );
//
//    if (seats.size() != bsdto.getSeats().size()) {
//        throw new SeatsNotFoundException();
//    }
//
//    int totalprice = 0;
//
//    // Validate seats and calculate total price
//    for (Seat seat : seats) {
//
//        if (!seat.getStatus().equals("AVAILABLE")) {
//            throw new RuntimeException(
//                "Seat " + seat.getSeatno() + " is already booked"
//            );
//        }
//
//        totalprice += seat.getCatagoryprice();
//    }
//
//    // Freeze selected seats
//    for (Seat seat : seats) {
//        seat.setStatus("freez");
//    }
//
//    seatrepo.saveAll(seats);
//
//    // Set calculated price in DTO
//    bsdto.setTotalprice(totalprice);
//
//    return bsdto;
//}

	public String bookSeats(BookSeatDTO dto) {

	    List<Seat> seats = seatrepo.findByShow_IdAndSeatnoIn(dto.getShowid(), dto.getSeats());

	    if (seats.size() != dto.getSeats().size()) {
	        throw new RuntimeException("Seats not found");
	    }

	    // Check database availability
	    for (Seat seat : seats) {

	        if (!seat.getStatus().equalsIgnoreCase("AVAILABLE")) {
	            throw new RuntimeException(
	                    seat.getSeatno() + " is already booked");
	        }
	    }

	    // Freeze seats in Redis for 5 minutes
	    List<String> lockedKeys = new ArrayList<>();

	    for (String seatno : dto.getSeats()) {

	        String key = "show:" + dto.getShowid() + ":seat:" + seatno;

	        Boolean locked = redisTemplate.opsForValue() .setIfAbsent(key, "customer:" + dto.getCustomerid(), Duration.ofMinutes(5));

	        if (Boolean.FALSE.equals(locked)) {

	            // Release previously frozen seats
	            for (String lockedKey : lockedKeys) {
	                redisTemplate.delete(lockedKey);
	            }

	            throw new RuntimeException(
	                    seatno + " is already frozen by another customer");
	        }

	        lockedKeys.add(key);
	    }

	    return "Seats frozen successfully for 3 minutes. Proceed to payment.";
	}
	
	
	
	
	
	
	@Transactional
	public ConfirmTiketConsentDTO confirmBooking(BookingConfirmDTO dto) {

		System.out.println("========== CONFIRM BOOKING ==========");
		System.out.println("Payment: " + dto.isPaymentSuccess());
		System.out.println("Customer: " + dto.getCustomerid());
		System.out.println("Show: " + dto.getShowid());
		System.out.println("Seats: " + dto.getSeats());
	    List<Seat> seats = seatrepo.findByShow_IdAndSeatnoIn(
	            dto.getShowid(), dto.getSeats());

	    if (seats.size() != dto.getSeats().size()) {
	        throw new RuntimeException("Seats not found");
	    }

	    // 2. Verify Redis locks
	    for (String seatno : dto.getSeats()) {

	        String key = "show:" + dto.getShowid()
	                   + ":seat:" + seatno;

	        String value = redisTemplate.opsForValue().get(key);

	        if (!("customer:" + dto.getCustomerid()).equals(value)) {
	            throw new RuntimeException("Seat freezing expired or belongs to another customer");
	        }
	    }

	    // 3. Get show details
	    Show show = showrepo.findById(dto.getShowid())
	            .orElseThrow(() -> new RuntimeException("Show not found"));

	    // 4. Prepare confirmation DTO
	    ConfirmTiketConsentDTO consent = new ConfirmTiketConsentDTO();

	    consent.setMovieName(show.getMovie().getTitle());
	    consent.setDate(show.getDate());
	    consent.setTime(show.getTime());
	    consent.setLanguage(show.getLanguage());

	    consent.setNoofSeats(seats.size());
	    consent.setSeats(dto.getSeats());
	    int totalprice = 0;

	    for (Seat seat : seats) {
	        totalprice += seat.getCatagoryprice();
	    }
	    consent.setTicketPrice(totalprice);

	    consent.setTheatreName(show.getTheater().getName());
	    consent.setScreenNo(show.getScreenno());

	    consent.setCustomername(dto.getCustomerid());
	    
	    
	    if (dto.isPaymentSuccess()) {
	    	 System.out.println("Payment successful. Updating seats...");
	        for (Seat seat : seats) {
	        	  System.out.println("Updating seat: " + seat.getSeatno());
	            seat.setStatus("BOOKED");
	        }

	        seatrepo.saveAll(seats);

	        // Release Redis locks belonging to this customer
	        for (String seatno : dto.getSeats()) {

	            String key = "show:" + dto.getShowid() + ":seat:" + seatno;

	            String value = redisTemplate.opsForValue().get(key);

	            if (("customer:" + dto.getCustomerid()).equals(value)) {
	                redisTemplate.delete(key);
	            }
	        }
	    }

	    return consent;
	}
	
	
	
	
	
	
	
	
	
	
	
	public ShowDeetsDTO findShowDetails(long showid) {

		Show show = showrepo.findById(showid).orElseThrow(() -> new ShowNotFoundException());

		ShowDeetsDTO dto = new ShowDeetsDTO();

		dto.setShowid(show.getId());
		dto.setShowTime(show.getTime());
		dto.setMovieName(show.getMovie().getTitle());
		dto.setScreenno((show.getScreenno()));
		dto.setDate(show.getDate());
		dto.setLanguage(show.getLanguage());
		dto.setTheatreName(show.getTheater().getName());
		dto.setThearterid((int) show.getTheater().getId());

		return dto;
	}

	public Theater UpdateTheaterbyid(Long theaterid, UpdateTheaterDTO uptdto) {
		Theater theater = tr.findById(theaterid).orElseThrow(() -> new TheaterNotFoundException());
//	 Optional<Theater> thr=tr.findById(theaterid);
//	if(thr.isEmpty()) {
//		throw new TheaterNotFoundException();
//	}
//	 Theater theater = thr.get();

		theater.setName(uptdto.getName());
		theater.setMailid(uptdto.getMailid());
		theater.setContactnumber(uptdto.getContactnum());
		theater.setTotalscreens(uptdto.getTotalscreens());

		return tr.save(theater);

	}

	public ResponseEntity<ResponseStructure<Show>> DeleteShowinTheater(long theaterid, long showid) {
		Theater theater = tr.findById(theaterid).orElseThrow(() -> new TheaterNotFoundException());
		Show showToDelete = null;
		for (Show show : theater.getAllplayingshows()) {

			if (show.getId() == showid) {
				showToDelete = show;
				break;
			}
		}
		if (showToDelete == null) {
			throw new ShowNotFoundException();
		}
		theater.getAllplayingshows().remove(showToDelete);
		tr.save(theater);
		showrepo.delete(showToDelete);
		ResponseStructure<Show> rst = new ResponseStructure<>();

		rst.setStatuscode(HttpStatus.OK.value());
		rst.setMesaage("Show deleted successfully");
		rst.setData(showToDelete);
		return new ResponseEntity<ResponseStructure<Show>>(rst, HttpStatus.OK);
	}

	public List<Show> ShowofMovieinTheater(long theaterid, String movieTitle) {
		Theater theater = tr.findById(theaterid).orElseThrow(() -> new TheaterNotFoundException());

		List<Show> result = new ArrayList<>();

		for (Show show : theater.getAllplayingshows()) {

			if (show.getMovie() != null && show.getMovie().getTitle() != null
					&& show.getMovie().getTitle().equalsIgnoreCase(movieTitle)) {
				result.add(show);
			}
		}

		return result;
	}

	public ResponseEntity<ResponseStructure<List<Show>>> ShowofDateinTheater(long theaterid, String date) {
		Theater theater = tr.findById(theaterid).orElseThrow(() -> new TheaterNotFoundException());

		List<Show> result = new ArrayList<>();
		for (Show show : theater.getAllplayingshows()) {

			if (show.getDate() != null && show.getDate().equals(date)) {
				result.add(show);
			}
		}
		if (result.isEmpty()) {
			throw new ShowNotFoundException();
		}

		ResponseStructure<List<Show>> rst = new ResponseStructure<>();

		rst.setStatuscode(HttpStatus.OK.value());
		rst.setMesaage("Shows found on date successfully");
		rst.setData(result);

		return new ResponseEntity<ResponseStructure<List<Show>>>(rst, HttpStatus.OK);
	}

	public ResponseEntity<ResponseStructure<List<Show>>> ShowofScreennoinTheater(long theaterid, int screenno) {

		Theater theater = tr.findById(theaterid).orElseThrow(() -> new TheaterNotFoundException());

		List<Show> result = new ArrayList<>();

		for (Show show : theater.getAllplayingshows()) {

			if (show.getScreenno() == screenno) {
				result.add(show);
			}
		}

		if (result.isEmpty()) {
			throw new ShowNotFoundException();
		}

		ResponseStructure<List<Show>> rst = new ResponseStructure<>();

		rst.setStatuscode(HttpStatus.OK.value());
		rst.setMesaage("Shows found for screen successfully");
		rst.setData(result);

		return new ResponseEntity<ResponseStructure<List<Show>>>(rst, HttpStatus.OK);
	}

	
	public ResponseEntity<ResponseStructure<List<Seat>>> cancelSeatSelection(long custmerid) {
		Set<String> keys = redisTemplate.keys("show:*:seat:*");
	    List<Long> showIds = new ArrayList<>();
	    if (keys != null) {
	        for (String key : keys) {
	            String value = redisTemplate.opsForValue().get(key);
	            if (("customer:"+custmerid).equals(value)) {
	                // Extract showid from Redis key
	                String[] parts = key.split(":");
	                long showid = Long.parseLong(parts[1]);
	                // Delete customer's frozen seat
	                redisTemplate.delete(key);
	                // Store showid only once
	                if (!showIds.contains(showid)) {
	                    showIds.add(showid);
	                }
	            }
	        }
	    }

	    // Fetch updated available seats
	    List<Seat> availableSeats = new ArrayList<>();
	    for (Long showid : showIds) {
	        List<Seat> seats=seatrepo.findByShow_IdAndStatus(showid, "AVAILABLE");
	        for (Seat seat : seats) {
	            String key = "show:" + showid + ":seat:" + seat.getSeatno();
	            Boolean locked = redisTemplate.hasKey(key);
	            if (!Boolean.TRUE.equals(locked)) {
	                availableSeats.add(seat);
	            }
	        }
	    }

	    ResponseStructure<List<Seat>> rs = new ResponseStructure<>();
	    rs.setStatuscode(HttpStatus.OK.value());
	    rs.setMesaage("Seat selection cancelled and available seats fetched successfully");
	    rs.setData(availableSeats);
	    return new ResponseEntity<ResponseStructure<List<Seat>>>(rs, HttpStatus.OK);
	}
	
	
	
	
	
	
	
	
	public ResponseEntity<ResponseStructure<List<String>>> getBookingStatus(long showid, List<String> seats) {

		 List<String> statusList = new ArrayList<>();

		    for (String seatno : seats) {

		        boolean booked = seatrepo.existsByShow_IdAndSeatnoAndStatus(showid, seatno,"BOOKED");

		        if (booked) {
		            statusList.add(seatno + " : Booked");
		        }
		        else {

		            String key="show:"+showid+":seat:"+seatno;

		            String value = redisTemplate.opsForValue().get(key);

		            if (value != null) {
		                statusList.add(seatno+":Freezed");
		            }
		            else {
		                statusList.add(seatno+":Available");
		            }
		        }
		    }

		    ResponseStructure<List<String>> rs = new ResponseStructure<>();

		    rs.setStatuscode(HttpStatus.OK.value());
		    rs.setMesaage("Seat status fetched successfully");
		    rs.setData(statusList);

		    return new ResponseEntity<ResponseStructure<List<String>>>(rs, HttpStatus.OK);
	}

	
	
	
	public ResponseEntity<ResponseStructure<List<Seat>>> getBokkedseatsinShow(long showid) {
		List<Seat> seats =seatrepo.findByShow_IdAndStatus(showid, "BOOKED");
	    ResponseStructure<List<Seat>> rs = new ResponseStructure<>();
	    rs.setStatuscode(HttpStatus.OK.value());
	    rs.setMesaage("Booked seats fetched successfully");
	    rs.setData(seats);

	    return new ResponseEntity<ResponseStructure<List<Seat>>>(rs, HttpStatus.OK);
	}
	
	
	
	public ResponseEntity<ResponseStructure<List<Seat>>> getSeatLayout(long showid) {

		List<Seat> seats = seatrepo.findByShow_Id(showid);

		System.out.println("Total seats: " + seats.size());

//		for (Seat seat : seats) {
//			System.out.println(seat.getSeatno() + " : " + seat.getStatus());
//		}
//
//		if (seats.isEmpty()) {
//			throw new SeatsNotFoundException();
//		}

		ResponseStructure<List<Seat>> srs = new ResponseStructure<>();

		srs.setStatuscode(HttpStatus.OK.value());
		srs.setMesaage("seatsLayout fetched successfully");
		srs.setData(seats);

		return new ResponseEntity<ResponseStructure<List<Seat>>>(srs, HttpStatus.OK);
	}

	public ResponseEntity<ResponseStructure<List<String>>> getFreezedSeats(long showid) {
		  List<Seat> seats = seatrepo.findByShow_Id(showid);

		    List<String> freezedSeats = new ArrayList<>();

		    for (Seat seat : seats) {

		        String key = "show:" + showid + ":seat:" + seat.getSeatno();

		        String value = redisTemplate.opsForValue().get(key);

		        if (value != null) {
		            freezedSeats.add(seat.getSeatno());
		        }
		    }

		    ResponseStructure<List<String>> rs = new ResponseStructure<>();

		    rs.setStatuscode(HttpStatus.OK.value());
		    rs.setMesaage("Freezed seats fetched successfully");
		    rs.setData(freezedSeats);

		    return new ResponseEntity<ResponseStructure<List<String>>>(rs, HttpStatus.OK);
	}

	public ResponseEntity<ResponseStructure<List<String>>> getSeatOccupancystats(long showid) {
		 List<Seat> seats = seatrepo.findByShow_Id(showid);
		    int total = seats.size();
		    int booked = 0;
		    int freezed = 0;
		    int available = 0;
		    for (Seat seat : seats) {
		        if (seat.getStatus().equalsIgnoreCase("BOOKED")) {
		            booked++;
		        }
		        else 
		        {
		            String key = "show:" + showid + ":seat:" + seat.getSeatno();

		            String value = redisTemplate.opsForValue().get(key);

		            if (value != null)
		            {
		                freezed++;
		            }
		            else 
		            {
		                available++;
		            }
		        }
		    }
		    List<String> stats = new ArrayList<>();
		    stats.add("Total Seats: " + total);
		    stats.add("Booked Seats: " + booked);
		    stats.add("Freezed Seats: " + freezed);
		    stats.add("Available Seats: " + available);
		    
		    ResponseStructure<List<String>> rs = new ResponseStructure<>();
		    rs.setStatuscode(HttpStatus.OK.value());
		    rs.setMesaage("Seat occupancy statistics fetched successfully");
		    rs.setData(stats);
		    return new ResponseEntity<ResponseStructure<List<String>>>(rs, HttpStatus.OK);
	}


	
	
	
	
	
}
