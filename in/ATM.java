package banksystem.in;


public class ATM implements ATMoperation{
	private int pin = 0;
	double balance = 0.00;
	

	@Override
	public void deposit(double bal) {
		balance += bal;
		
	}

	@Override
	public void withdraw(double bal) {
			balance -= bal;


	}

	@Override
	public void checkBalance() {
		System.out.println(balance);
		
		
	}


	public int getPin() {
		return pin;
	}

	public void setPin(int pin) {
		this.pin = pin;
	}
	

}
