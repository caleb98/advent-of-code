pub trait Solver {
    fn part_one(&mut self, input: &str);
    fn part_two(&mut self, input: &str);
}

struct FnSolver<S, A, B> {
    state: S,
    part_one: A,
    part_two: B,
}

impl<S, A, B> Solver for FnSolver<S, A, B>
where
    A: FnMut(&str, &mut S),
    B: FnMut(&str, &mut S),
{
    fn part_one(&mut self, input: &str) {
        (self.part_one)(input, &mut self.state)
    }

    fn part_two(&mut self, input: &str) {
        (self.part_two)(input, &mut self.state)
    }
}

fn elide_state(mut func: impl FnMut(&str)) -> impl FnMut(&str, &mut ()) {
    move |i, _| func(i)
}

impl<A> From<(A,)> for Box<dyn Solver>
where
    A: FnMut(&str) + 'static,
{
    fn from((part_one,): (A,)) -> Self {
        Box::new(FnSolver {
            state: (),
            part_one: elide_state(part_one),
            part_two: elide_state(|_| {}),
        })
    }
}

impl<A, B> From<(A, B)> for Box<dyn Solver>
where
    A: FnMut(&str) + 'static,
    B: FnMut(&str) + 'static,
{
    fn from((part_one, part_two): (A, B)) -> Self {
        Box::new(FnSolver {
            state: (),
            part_one: elide_state(part_one),
            part_two: elide_state(part_two),
        })
    }
}

impl<S, A, B> From<(A, B, S)> for Box<dyn Solver>
where
    S: 'static,
    A: FnMut(&str, &mut S) + 'static,
    B: FnMut(&str, &mut S) + 'static,
{
    fn from((part_one, part_two, state): (A, B, S)) -> Self {
        Box::new(FnSolver {
            state,
            part_one,
            part_two,
        })
    }
}
