/**
 * 
 */
package no.hvl.dat152.rest.ws.service;

import java.util.List;

import java.time.LocalDate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;

import no.hvl.dat152.rest.ws.exceptions.OrderNotFoundException;
import no.hvl.dat152.rest.ws.exceptions.UnauthorizedOrderActionException;
import no.hvl.dat152.rest.ws.model.Order;
import no.hvl.dat152.rest.ws.repository.OrderRepository;
import no.hvl.dat152.rest.ws.security.UserDetailsImpl;

/**
 * @author tdoy
 */
@Service
public class OrderService {

	@Autowired
	private OrderRepository orderRepository;
    
	public Order saveOrder(Order order) {
		order = orderRepository.save(order);
		return order;
	}
    
	public Order findOrder(Long id) throws OrderNotFoundException {
		Order order = orderRepository.findById(id)
				.orElseThrow(()-> new OrderNotFoundException("Order with id: "+id+" not found in the order list!"));
		return order;
	}

	public void deleteOrder(Long id) {
		orderRepository.findById(id).ifPresentOrElse(o -> orderRepository.deleteById(id), () -> {});
	}

	public List<Order> findAllOrders(){
		return (List<Order>) orderRepository.findAll();
	}

	public List<Order> findOrdersByExpiryDate(LocalDate expiry, Pageable page) {
		Page<Order> p = orderRepository.findByExpiryBefore(expiry, page);
		return p.getContent();
	}

	public Order updateOrder(Order order, Long id) {
		Order existing = orderRepository.findById(id).orElse(null);
		if (existing == null) return null;
		existing.setIsbn(order.getIsbn());
		existing.setExpiry(order.getExpiry());
		return orderRepository.save(existing);
	}
	

}
