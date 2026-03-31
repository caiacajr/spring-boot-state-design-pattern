package com.example.state_design_pattern.domain.car.states;

public enum CarStateType {
    REVERSE {
        @Override
        public CarState getStateInstance() { return new Reverse(); }
    },
    STOPPED {
        @Override
        public CarState getStateInstance() { return new Stopped(); }
    },
    LOW_GEAR {
        @Override
        public CarState getStateInstance() { return new LowGear(); }
    },
    MEDIUM_GEAR {
        @Override
        public CarState getStateInstance() { return new MediumGear(); }
    },
    HIGH_GEAR {
        @Override
        public CarState getStateInstance() { return new HighGear(); }
    };

    public abstract CarState getStateInstance();
}
