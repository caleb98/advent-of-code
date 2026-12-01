pub trait Solver {
    fn set_input(&mut self, input: String);
    fn part_one(&mut self);
    fn part_two(&mut self);
}

pub trait IntoSolver {
    fn into_solver(self: Box<Self>) -> Box<dyn Solver>;
}

impl<T> IntoSolver for T
where
    T: Into<Box<dyn Solver>>,
{
    fn into_solver(self: Box<T>) -> Box<dyn Solver> {
        T::into(*self)
    }
}

pub(crate) struct FnSolver<A, B> {
    input: String,
    part_one: Option<A>,
    part_two: Option<B>,
}

impl<A, B> Solver for FnSolver<A, B>
where
    A: FnMut(String) + 'static,
    B: FnMut(String) + 'static,
{
    fn set_input(&mut self, input: String) {
        self.input = input;
    }

    fn part_one(&mut self) {
        match &mut self.part_one {
            Some(part_one) => part_one(self.input.clone()),
            None => println!("part one not implemented"),
        }
    }

    fn part_two(&mut self) {
        match &mut self.part_two {
            Some(part_two) => part_two(self.input.clone()),
            None => println!("part two not implemented"),
        }
    }
}

pub(crate) struct StatefulFnSolver<A, B, S> {
    input: String,
    state: S,
    part_one: Option<A>,
    part_two: Option<B>,
}

impl<A, B, S> Solver for StatefulFnSolver<A, B, S>
where
    A: FnMut(String, &mut S) + 'static,
    B: FnMut(String, &mut S) + 'static,
{
    fn set_input(&mut self, input: String) {
        self.input = input;
    }

    fn part_one(&mut self) {
        match &mut self.part_one {
            Some(part_one) => part_one(self.input.clone(), &mut self.state),
            None => println!("part one not implemented"),
        }
    }

    fn part_two(&mut self) {
        match &mut self.part_two {
            Some(part_two) => part_two(self.input.clone(), &mut self.state),
            None => println!("part two not implemented"),
        }
    }
}

impl<A, B> From<(A, B)> for Box<dyn Solver>
where
    A: FnMut(String) + 'static,
    B: FnMut(String) + 'static,
{
    fn from((part_one, part_two): (A, B)) -> Self {
        Box::new(FnSolver {
            input: String::new(),
            part_one: Some(part_one),
            part_two: Some(part_two),
        })
    }
}

impl<A, B, S> From<(A, B, S)> for Box<dyn Solver>
where
    A: FnMut(String, &mut S) + 'static,
    B: FnMut(String, &mut S) + 'static,
    S: 'static,
{
    fn from((part_one, part_two, default_state): (A, B, S)) -> Self {
        Box::new(StatefulFnSolver {
            input: String::new(),
            state: default_state,
            part_one: Some(part_one),
            part_two: Some(part_two),
        })
    }
}

impl<T> From<(T,)> for Box<dyn Solver>
where
    T: FnMut(String) + 'static,
{
    fn from((part_one,): (T,)) -> Self {
        Box::new(FnSolver::<T, T> {
            input: String::new(),
            part_one: Some(part_one),
            part_two: None,
        })
    }
}
