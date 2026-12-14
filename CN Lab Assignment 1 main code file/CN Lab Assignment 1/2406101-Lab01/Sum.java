    class Adder implements Runnable
    {
        private int start ,end , sum = 0;
        public Adder(int start , int end)
        {
            this.start = start;
            this.end = end;
        }

        public void run()
        {
            for(int i = start ;i < end ; i++)
            {
                sum += i;
            }
        }

        public int getSum()
        {
                return sum;
        }
        
    }

    public class Sum
    {
    public static void main(String[] args) throws InterruptedException
    {
        Adder a1 = new Adder(1,6);
        Adder a2 = new Adder(6,11);

        Thread t1 = new Thread(a1);
        Thread t2 = new Thread(a2);

        t1.start();
        t2.start();

        t1.join();
        t2.join();

        int totalSum = a1.getSum() + a2.getSum();

        System.out.println("Sum = " + totalSum);
        }
    }


    // Conclusion //

    //From this program, I learned how to use multithreading in Java with the Runnable interface. I learned how to create and run multiple threads using the Thread class. I also understood how to divide a task into different parts and execute them using separate threads. The join() method helped me understand how to wait for threads to complete before getting the final result. Overall, this program gave me a basic understanding of thread creation, execution, synchronization, and combining results.

