package com.project.theaterserviceRepository;

import java.util.List;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.project.theaterserviceEntity.Seat;
import com.project.theaterserviceEntity.Show;

import jakarta.persistence.LockModeType;

public interface SeatRepository extends JpaRepository<Seat,Integer> {

	
	
	List<Seat> findByShow_IdAndStatus(int id, String status);
	Seat getBySeatno(String seatno);
	Seat findBySeatnoAndShow(String seatno, Show shw);
	Seat findByShow_IdAndShowTitleAndSeatno(long showid, String title, String seatno);
	List<Seat> findByShow_IdAndSeatnoIn(long showid, List<String> seats);
	
	
//	@Query("""
//	    SELECT s FROM Seat s
//	    WHERE s.show.id = :showid
//	    AND s.seatno IN :seats
//	    """)
//	List<Seat> findSeatsForBooking( @Param("showid") long showid, @Param("seats") List<String> seats);
//
//	
	
	boolean existsByShow_IdAndSeatnoAndStatus(long showid, String seatno, String string);
	List<Seat> findByShow_IdAndStatus(long showid, String status);
	List<Seat> findByShow_Id(long showid);
	
	
	
}
