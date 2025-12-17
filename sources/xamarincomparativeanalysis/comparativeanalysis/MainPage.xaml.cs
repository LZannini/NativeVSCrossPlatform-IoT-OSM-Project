using System;
using System.Collections.Generic;
using System.ComponentModel;
using System.Linq;
using System.Text;
using System.Threading.Tasks;
using Xamarin.Forms;

namespace comparativeanalysis
{
    public partial class MainPage : ContentPage
    {
        public MainPage()
        {
            InitializeComponent();


        }


        private async void HandleBenchClicked(object sender, EventArgs e)
	{
    		int r = 300000; // sequenza lunga
    		Random rnd = new Random();
    		double result = 0;
    		List<double> buffer = new List<double>();

    		DateTime startTime = DateTime.Now;

    		for (int i = 0; i < r; i++)
    		{
        		// 1. numeri casuali
        		double a = rnd.NextDouble() * 100000;
        		double b = rnd.NextDouble() * 100000;

        		// 2. calcolo aritmetico
       		 	double x = (a * b) / (a + 1);

        		// 3. trigonometria
        		double y = Math.Sin(x) * Math.Cos(x);

        		// 4. lista
        		buffer.Add(y);
        		if (buffer.Count > 5)
            		buffer.RemoveAt(0);
        		double s = buffer.Sum();

        		// 5. conversione
        		double z = double.Parse(s.ToString());

        		// 6. accumulo finale
        		result += z;
    		}

    		TimeSpan elapsedTime = DateTime.Now - startTime;

    		resultLabel.Text = result.ToString();

    		await DisplayAlert(
        		"Benchmark Result",
        		$"Time: {elapsedTime.TotalMilliseconds} ms",
        		"OK"
    		);
	}




        private void HandleButtonClicked(object sender, EventArgs e)
        {
            Button button = (Button)sender;
            string pressed = button.Text;

            if (pressed == "C")
            {
                resultLabel.Text = "";
            }
            else if (pressed == "DEL")
            {
                if (resultLabel.Text.Length > 0)
                {
                    resultLabel.Text = resultLabel.Text.Remove(resultLabel.Text.Length - 1);
                }
            }
            else if (pressed == "=")
            {
                string expression = resultLabel.Text;

                // Use a DataTable to evaluate the expression
                System.Data.DataTable table = new System.Data.DataTable();
                try
                {
                    var result = table.Compute(expression, "");
                    resultLabel.Text = result.ToString();
                }
                catch
                {
                    resultLabel.Text = "Error";
                }
            }
            else
            {
                resultLabel.Text += pressed;
            }
        }

    }
}
