package nghia0106;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableAsync
@EnableScheduling

@SpringBootApplication
public class NghiaApplication {
	public static void main(String[] args) {
		SpringApplication.run(NghiaApplication.class, args);
		// Scanner sc = new Scanner(System.in);
        // List<Integer> list = new ArrayList<>();

        // while (sc.hasNextInt()) {
        //     list.add(sc.nextInt());
        // }
		// int duoi5=0;
		// int tren5=0;
		// int s56=0;
		// int s78=0;
		// int s910=0;
		// double tong=0;

		// for(int i=0;i<list.size();i++)
		// {
		// 	if(list.get(i)<5)
		// 	{
		// 		duoi5++;
		// 		tong =tong+list.get(i);
		// 	}
		// 	else 
		// 	{
		// 		tong =tong+list.get(i);
		// 		tren5++;
		// 		if(list.get(i)==5||(list.get(i)==6))
		// 			s56++;
		// 		else if(list.get(i)==7||(list.get(i)==8))
		// 			s78++;
		// 		else if(list.get(i)==9||(list.get(i)==10))
		// 			s910++;

		// 	}
			
		// }
		// System.out.println("Điểm>=5: "+tren5+"/"+list.size()+"="+(tren5/list.size())*100+"  ;Điểm TB cộng là:"+tong/list.size());

		// System.out.println("diem 5,6: " + s56 + "/" + list.size() + " = " + String.format("%.2f", (float)s56 / list.size() * 100) + "%");
		// System.out.println("diem 7,8: " + s78 + "/" + list.size() + " = " + String.format("%.2f", (float)s78 / list.size() * 100) + "%");
		// System.out.println("diem 9,10: " + s910 + "/" + list.size() + " = " + String.format("%.2f", (float)s910 / list.size() * 100) + "%");
		// System.out.println("diem <5:   "+duoi5+"/"+list.size()+" = " + String.format("%.0f", (float)duoi5 / list.size() * 100) + "%");




	}

}
