/**
 * 
 */
package no.hvl.dat152.rest.ws.controller;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.hateoas.Link;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import no.hvl.dat152.rest.ws.exceptions.OrderNotFoundException;
import no.hvl.dat152.rest.ws.exceptions.UserNotFoundException;
import no.hvl.dat152.rest.ws.model.Order;
import no.hvl.dat152.rest.ws.service.OrderService;

/**
 * @author tdoy
 */
@RestController
@RequestMapping("/elibrary/api/v1")
public class OrderController {
    
	@Autowired
	private OrderService orderService;

	@GetMapping("/orders")
	public ResponseEntity<Object> getAllBorrowOrders(@RequestParam(required = false) String expiry,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size) {

		List<Order> orders = new ArrayList<>();
		if (expiry != null && !expiry.isEmpty()) {
			LocalDate exp = LocalDate.parse(expiry);
			Pageable p = PageRequest.of(page, size);
			orders = orderService.findByExpiryDate(exp, p);
		} else {
			Pageable p = PageRequest.of(page, size);
			orders = orderService.findByExpiryDate(LocalDate.now().plusYears(100), p); // fallback: all
			// if page/size requested specifically, try to limit using findAllOrders
			if (page == 0 && size == 10) orders = orderService.findAllOrders();
		}

		if (orders.isEmpty()) return new ResponseEntity<>(HttpStatus.NO_CONTENT);
		return new ResponseEntity<>(orders, HttpStatus.OK);
	}

	@GetMapping("/orders/{id}")
	public ResponseEntity<Object> getBorrowOrder(@PathVariable Long id) {
		try {
			Order order = orderService.findOrder(id);
			// add HATEOAS link
			Link self = linkTo(methodOn(OrderController.class).getBorrowOrder(id)).withSelfRel();
			order.add(self);
			return new ResponseEntity<>(order, HttpStatus.OK);
		} catch (OrderNotFoundException e) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
	}

	@PutMapping("/orders/{id}")
	public ResponseEntity<Object> updateOrder(@RequestBody Order order, @PathVariable Long id) throws OrderNotFoundException{
		Order existing = orderService.updateOrder(order, id);
		if (existing == null) return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		return new ResponseEntity<>(existing, HttpStatus.OK);
	}

	@DeleteMapping("/orders/{id}")
	public ResponseEntity<Object> deleteBookOrder(@PathVariable Long id) {
		orderService.deleteOrder(id);
		return new ResponseEntity<>(HttpStatus.OK);
	}
	
}
