package com.alpha.customerservice.Entity;


	import java.util.List;

	import jakarta.persistence.CascadeType;
	import jakarta.persistence.Entity;
	import jakarta.persistence.GeneratedValue;
	import jakarta.persistence.GenerationType;
	import jakarta.persistence.Id;
	import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;


	@Entity
	public class Customer {
		
		@Id
		@GeneratedValue(strategy = GenerationType.AUTO)
		private long id;
		private String name;
		private String mail;
		private long phonenumber;
		private int age;
		private String gender;
		
		@OneToMany(mappedBy = "customer",cascade = CascadeType.ALL)
		private List<Ticket> ticket;

		public Customer(long id, String name, String mail, long phonenumber, int age, String gender, List<Ticket> ticket) {
			super();
			this.id = id;
			this.name = name;
			this.mail = mail;
			this.phonenumber = phonenumber;
			this.age = age;
			this.gender = gender;
			this.ticket = ticket;
		}

		public Customer() {
			super();
		}

		public long getId() {
			return id;
		}

		public void setId(long id) {
			this.id = id;
		}

		public String getName() {
			return name;
		}

		public void setName(String name) {
			this.name = name;
		}

		public String getMail() {
			return mail;
		}

		public void setMail(String mail) {
			this.mail = mail;
		}

		public long getPhonenumber() {
			return phonenumber;
		}

		public void setPhonenumber(long phonenumber) {
			this.phonenumber = phonenumber;
		}

		public int getAge() {
			return age;
		}

		public void setAge(int age) {
			this.age = age;
		}

		public String getGender() {
			return gender;
		}

		public void setGender(String gender) {
			this.gender = gender;
		}

		public List<Ticket> getTicket() {
			return ticket;
		}

		public void setTicket(List<Ticket> ticket) {
			this.ticket = ticket;
		}
		
		

	}


