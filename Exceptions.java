/** Custom checked exceptions for the hospital application. */
class HospitalException extends Exception { HospitalException(String message){super(message);} }
class RoomNotAvailableException extends HospitalException { RoomNotAvailableException(String message){super(message);} }
class PatientNotFoundException extends HospitalException { PatientNotFoundException(String message){super(message);} }
class InvalidTransferException extends HospitalException { InvalidTransferException(String message){super(message);} }
