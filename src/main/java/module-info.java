module org.prelle.muddown {
	exports org.prelle.muddown;
	
	opens org.prelle.muddown to com.google.gson;
	
	requires lombok;
	requires com.google.gson;
	requires org.prelle.mudevents;
}