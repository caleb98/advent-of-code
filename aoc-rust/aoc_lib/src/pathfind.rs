use std::{
    collections::{HashMap, VecDeque},
    hash::Hash,
    ops::Add,
};

pub fn compute_costs_exhaustive<N, A, T, C>(
    get_adj: A,
    get_cost: T,
    start: N,
    base_cost: C,
) -> HashMap<N, C>
where
    N: Eq + Hash + Copy,
    C: Add<Output = C> + PartialOrd + Copy,
    A: Fn(&N) -> Vec<N>,
    T: Fn(&N, &N) -> C,
{
    let mut costs = HashMap::new();
    let mut queue = VecDeque::new();

    costs.insert(start, base_cost);
    queue.push_back(start);

    while let Some(current) = queue.pop_front() {
        let current_cost = *costs
            .get(&current)
            .expect("Any node added to the queue should have a cost registered.");

        for adj in get_adj(&current) {
            let transition_cost = get_cost(&current, &adj);
            let cost_from_current = current_cost + transition_cost;

            match costs.get(&adj).copied() {
                Some(adj_cost) => {
                    if cost_from_current < adj_cost {
                        costs.insert(adj, cost_from_current);
                        queue.push_back(adj);
                    }
                }
                None => {
                    costs.insert(adj, cost_from_current);
                    queue.push_back(adj);
                }
            }
        }
    }

    costs
}
