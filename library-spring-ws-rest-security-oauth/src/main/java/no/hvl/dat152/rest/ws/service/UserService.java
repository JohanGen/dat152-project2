/**
 * 
 */
package no.hvl.dat152.rest.ws.service;


import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import no.hvl.dat152.rest.ws.exceptions.OrderNotFoundException;
import no.hvl.dat152.rest.ws.exceptions.UserNotFoundException;
import no.hvl.dat152.rest.ws.model.Order;
import no.hvl.dat152.rest.ws.model.User;
import no.hvl.dat152.rest.ws.repository.UserRepository;

/**
 * @author tdoy
 */
@Service
public class UserService {

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private no.hvl.dat152.rest.ws.repository.OrderRepository orderRepository;

	public List<User> findAllUsers(){
		return (List<User>) userRepository.findAll();
	}

	public User findUser(Long userid) throws UserNotFoundException {
		User user = userRepository.findById(userid)
				.orElseThrow(()-> new UserNotFoundException("User with id: "+userid+" not found"));
		return user;
	}

	public User saveUser(User user) {
		return userRepository.save(user);
	}

	public void deleteUser(Long id) throws UserNotFoundException {
		User user = userRepository.findById(id)
				.orElseThrow(() -> new UserNotFoundException("User with id: "+id+" not found"));
		userRepository.delete(user);
	}

	public User updateUser(User user, Long id) {
		User existing = userRepository.findById(id).orElse(null);
		if (existing == null) return null;
		existing.setFirstname(user.getFirstname());
		existing.setLastname(user.getLastname());
		return userRepository.save(existing);
	}

	public java.util.Set<Order> getUserOrders(Long userid) {
		User user = userRepository.findById(userid).orElse(null);
		if (user == null) return null;
		return user.getOrders();
	}

	public Order getUserOrder(Long userid, Long oid) {
		User user = userRepository.findById(userid).orElse(null);
		if (user == null) return null;
		for (Order o : user.getOrders()) {
			if (o.getId().equals(oid)) return o;
		}
		return null;
	}

	@org.springframework.transaction.annotation.Transactional
	public void deleteOrderForUser(Long userid, Long oid) {
		User user = userRepository.findById(userid).orElse(null);
		if (user == null) return;
		Order toRemove = null;
		for (Order o : user.getOrders()) {
			if (o.getId().equals(oid)) { toRemove = o; break; }
		}
		if (toRemove != null) {
			user.removeOrder(toRemove);
			userRepository.save(user);
			orderRepository.deleteById(oid);
		}
	}

	@org.springframework.transaction.annotation.Transactional
	public User createOrdersForUser(Long userid, Order order) {
		User user = userRepository.findById(userid).orElse(null);
		if (user == null) return null;
		Order saved = orderRepository.save(order);
		user.addOrder(saved);
		return userRepository.save(user);
	}
}
