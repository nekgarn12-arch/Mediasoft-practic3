// 1. Создание класса Room
abstract class Room {
    private int roomNumber;
    private int maxPeople;
    private int pricePerNight;
    private boolean isBooked;

    // 2. Конструкторы
    public Room(int roomNumber, int maxPeople, int pricePerNight) {
        this.roomNumber = roomNumber;
        this.maxPeople = maxPeople;
        this.pricePerNight = pricePerNight;
        this.isBooked = false;
    }

    public Room(int roomNumber, int pricePerNight) {
        this.roomNumber = roomNumber;
        this.maxPeople = (int) (Math.random() * 4) + 1; // Случайное число от 1 до 4
        this.pricePerNight = pricePerNight;
        this.isBooked = false;
    }

    // Геттеры и сеттеры
    public int getRoomNumber() {
        return roomNumber;
    }

    public int getMaxPeople() {
        return maxPeople;
    }

    public int getPricePerNight() {
        return pricePerNight;
    }

    public boolean isBooked() {
        return isBooked;
    }

    public void setBooked(boolean booked) {
        isBooked = booked;
    }

    @Override
    public String toString() {
        return "Room{" +
                "roomNumber=" + roomNumber +
                ", maxPeople=" + maxPeople +
                ", pricePerNight=" + pricePerNight +
                ", isBooked=" + isBooked +
                '}';
    }
}

// 3. Иерархия наследования
class EconomyRoom extends Room {
    public EconomyRoom(int roomNumber, int maxPeople, int pricePerNight) {
        super(roomNumber, maxPeople, pricePerNight);
    }

    public EconomyRoom(int roomNumber, int pricePerNight) {
        super(roomNumber, pricePerNight);
    }
}

abstract class ProRoom extends Room {
    public ProRoom(int roomNumber, int maxPeople, int pricePerNight) {
        super(roomNumber, maxPeople, pricePerNight);
    }

    public ProRoom(int roomNumber, int pricePerNight) {
        super(roomNumber, pricePerNight);
    }
}

class StandardRoom extends ProRoom {
    public StandardRoom(int roomNumber, int maxPeople, int pricePerNight) {
        super(roomNumber, maxPeople, pricePerNight);
    }

    public StandardRoom(int roomNumber, int pricePerNight) {
        super(roomNumber, pricePerNight);
    }
}

class LuxRoom extends ProRoom {
    public LuxRoom(int roomNumber, int maxPeople, int pricePerNight) {
        super(roomNumber, maxPeople, pricePerNight);
    }

    public LuxRoom(int roomNumber, int pricePerNight) {
        super(roomNumber, pricePerNight);
    }
}

class UltraLuxRoom extends LuxRoom {
    public UltraLuxRoom(int roomNumber, int maxPeople, int pricePerNight) {
        super(roomNumber, maxPeople, pricePerNight);
    }

    public UltraLuxRoom(int roomNumber, int pricePerNight) {
        super(roomNumber, pricePerNight);
    }
}

// 8. Кастомная непроверяемая ошибка
class RoomAlreadyBookedException extends RuntimeException {
    public RoomAlreadyBookedException(String message) {
        super(message);
    }

    public RoomAlreadyBookedException(int roomNumber) {
        super("Комната №" + roomNumber + " уже забронирована!");
    }
}

// 5. Интерфейс RoomService с дженериком
interface RoomService<T extends Room> {
    void clean(T room);
    void reserve(T room);
    void free(T room);
}

// 6. Класс, имплементирующий интерфейс
class HotelRoomService<T extends Room> implements RoomService<T> {

    // 7. Реализация методов интерфейса
    @Override
    public void clean(T room) {
        System.out.println("Комната №" + room.getRoomNumber() + " очищена");
    }

    @Override
    public void reserve(T room) {
        if (room.isBooked()) {
            // 8. Выбрасываем ошибку при попытке бронирования занятой комнаты
            throw new RoomAlreadyBookedException(room.getRoomNumber());
        }
        room.setBooked(true);
        System.out.println("Комната №" + room.getRoomNumber() + " забронирована");
    }

    @Override
    public void free(T room) {
        room.setBooked(false);
        System.out.println("Комната №" + room.getRoomNumber() + " освобождена");
    }
}

// 9. Тестирование
public class HotelTest {
    public static void main(String[] args) {
        // Создаем сервис для работы с комнатами
        HotelRoomService<Room> roomService = new HotelRoomService<>();

        // Создаем различные типы комнат
        EconomyRoom economyRoom = new EconomyRoom(101, 2, 1000);
        StandardRoom standardRoom = new StandardRoom(201, 3, 2000);
        LuxRoom luxRoom = new LuxRoom(301, 2500);
        UltraLuxRoom ultraLuxRoom = new UltraLuxRoom(401, 4, 5000);

        // Тестируем сервис для EconomyRoom
        System.out.println("=== Тестирование EconomyRoom ===");
        testRoomService(roomService, economyRoom);

        // Тестируем сервис для StandardRoom
        System.out.println("\n=== Тестирование StandardRoom ===");
        testRoomService(roomService, standardRoom);

        // Тестируем сервис для LuxRoom
        System.out.println("\n=== Тестирование LuxRoom ===");
        testRoomService(roomService, luxRoom);

        // Тестируем сервис для UltraLuxRoom
        System.out.println("\n=== Тестирование UltraLuxRoom ===");
        testRoomService(roomService, ultraLuxRoom);

        // Тестируем обработку ошибки
        System.out.println("\n=== Тестирование ошибки бронирования ===");
        try {
            roomService.reserve(economyRoom); // Попытка повторного бронирования
        } catch (RoomAlreadyBookedException e) {
            System.out.println("Ошибка перехвачена: " + e.getMessage());
        }
    }

    private static void testRoomService(HotelRoomService<Room> service, Room room) {
        System.out.println("Исходное состояние: " + room);

        // Очистка комнаты
        service.clean(room);

        // Бронирование комнаты
        service.reserve(room);
        System.out.println("После бронирования: " + room);

        // Освобождение комнаты
        service.free(room);
        System.out.println("После освобождения: " + room);
    }
}