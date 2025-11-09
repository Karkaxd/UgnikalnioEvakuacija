package lt.ugnikalnis.evakuacija.model;




//  Paveldejimas – Citizen paveldi is abstrakcios klases "Entity"
public class Citizen extends Entity {
    //State pattern – gyventojas keicia elgesi priklausomai nuo busenos (ALIVE, DEAD, SAVED)
    public enum State { ALIVE, DEAD, SAVED }

    // Inkapsuliacija – laukai yra privatus, prieiga valdoma per getterius/setterius
    private State state;
    private int speed;
    private String type; // "Lėtas" arba "Greitas"

    public Citizen(Position startPosition, int speed, String type) {
        super(startPosition); // paveldetas position is Entity
        this.state = State.ALIVE;
        this.speed = speed;
        this.type = type;
    }

    public boolean isAlive() {
        return state == State.ALIVE;
    }

    public boolean isDead() {
        return state == State.DEAD;
    }

    public boolean isSaved() {
        return state == State.SAVED;
    }

    public void die() {
        this.state = State.DEAD;
    }

    public void save() {
        this.state = State.SAVED;
    }

    public int getSpeed() {
        return speed;
    }

    public String getType() {
        return type;
    }

    public void move(int newX, int newY) {
        if (isAlive()) {
            this.position = new Position(newX, newY);
        }
    }
    // Polimorfizmas – skirtingi Entity gali tureti savo update() elgesi
    @Override
    public void update() {
        if (isAlive()) {
            System.out.println(type + " gyventojas atnaujintas ties " + position);
        }
    }

    @Override
    public String toString() {
        return "Citizen{" +
                "position=" + position +
                ", state=" + state +
                ", speed=" + speed +
                ", type='" + type + '\'' +
                '}';
    }
}
