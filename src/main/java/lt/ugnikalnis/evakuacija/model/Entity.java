    package lt.ugnikalnis.evakuacija.model;


    public abstract class Entity {
        protected Position position; // bendras atributas visiems objektams su vieta

        public Entity(Position position) {
            this.position = position;
        }

        public Position getPosition() {
            return position;
        }

        public void setPosition(Position position) {
            this.position = position;
        }

        // Abstrakcija – abstrakti klase apibrezia bendra elgesi visiems zaidimo objektams

        public abstract void update();
    }
