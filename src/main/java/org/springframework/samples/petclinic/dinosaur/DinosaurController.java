package org.springframework.samples.petclinic.dinosaur;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/dinosaurs")
public class DinosaurController {

	private final DinosaurRepository dinosaurs;

	@Autowired
	public DinosaurController(DinosaurRepository dinosaurs) {
		this.dinosaurs = dinosaurs;
	}

	@InitBinder
	public void setAllowedFields(WebDataBinder dataBinder) {
		dataBinder.setDisallowedFields("id");
	}

	@ModelAttribute("dinosaur")
	public Dinosaur findDinosaur(@PathVariable(name = "dinosaurId", required = false) Integer dinosaurId) {
		return dinosaurId == null ? new Dinosaur()
				: this.dinosaurs.findById(dinosaurId)
					.orElseThrow(() -> new IllegalArgumentException("Dinosaur not found with id: " + dinosaurId
							+ ". Please ensure the ID is correct " + "and the dinosaur exists in the database."));
	}

	@GetMapping("/new")
	public String initCreationForm() {
		return "dinosaurs/createOrUpdateDinosaurForm";
	}

	@PostMapping("/new")
	public String processCreationForm(@Valid Dinosaur dinosaur, BindingResult result,
			RedirectAttributes redirectAttributes) {
		if (result.hasErrors()) {
			redirectAttributes.addFlashAttribute("error", "There was an error in creating the dinosaur.");
			return "dinosaurs/createOrUpdateDinosaurForm";
		}

		this.dinosaurs.save(dinosaur);
		redirectAttributes.addFlashAttribute("message", "New Dinosaur Created");
		return "redirect:/dinosaurs/" + dinosaur.getId();
	}

	@GetMapping("/find")
	public String initFindForm() {
		return "dinosaurs/findDinosaurs";
	}

	@GetMapping
	public String processFindForm(@RequestParam(defaultValue = "1") int page, Dinosaur dinosaur, BindingResult result,
			Model model) {
		// allow parameterless GET request for /dinosaurs to return all records
		if (dinosaur.getName() == null) {
			dinosaur.setName(""); // empty string signifies broadest possible search
		}

		// find dinosaurs by name
		Page<Dinosaur> dinosaursResults = findPaginatedForDinosaursName(page, dinosaur.getName());
		if (dinosaursResults.isEmpty()) {
			// no dinosaurs found
			result.rejectValue("name", "notFound", "not found");
			return "dinosaurs/findDinosaurs";
		}

		if (dinosaursResults.getTotalElements() == 1) {
			// 1 dinosaur found
			dinosaur = dinosaursResults.iterator().next();
			return "redirect:/dinosaurs/" + dinosaur.getId();
		}

		// multiple dinosaurs found
		return addPaginationModel(page, model, dinosaursResults);
	}

	private String addPaginationModel(int page, Model model, Page<Dinosaur> paginated) {
		List<Dinosaur> listDinosaurs = paginated.getContent();
		model.addAttribute("currentPage", page);
		model.addAttribute("totalPages", paginated.getTotalPages());
		model.addAttribute("totalItems", paginated.getTotalElements());
		model.addAttribute("listDinosaurs", listDinosaurs);
		return "dinosaurs/dinosaursList";
	}

	private Page<Dinosaur> findPaginatedForDinosaursName(int page, String name) {
		int pageSize = 5;
		Pageable pageable = PageRequest.of(page - 1, pageSize);
		return dinosaurs.findByNameStartingWith(name, pageable);
	}

	@GetMapping("/{dinosaurId}/edit")
	public String initUpdateDinosaurForm() {
		return "dinosaurs/createOrUpdateDinosaurForm";
	}

	@PostMapping("/{dinosaurId}/edit")
	public String processUpdateDinosaurForm(@Valid Dinosaur dinosaur, BindingResult result,
			@PathVariable("dinosaurId") int dinosaurId, RedirectAttributes redirectAttributes) {
		if (result.hasErrors()) {
			redirectAttributes.addFlashAttribute("error", "There was an error in updating the dinosaur.");
			return "dinosaurs/createOrUpdateDinosaurForm";
		}

		if (dinosaur.getId() != dinosaurId) {
			result.rejectValue("id", "mismatch", "The dinosaur ID in the form does not match the URL.");
			redirectAttributes.addFlashAttribute("error", "Dinosaur ID mismatch. Please try again.");
			return "redirect:/dinosaurs/{dinosaurId}/edit";
		}

		dinosaur.setId(dinosaurId);
		this.dinosaurs.save(dinosaur);
		redirectAttributes.addFlashAttribute("message", "Dinosaur Values Updated");
		return "redirect:/dinosaurs/{dinosaurId}";
	}

	/**
	 * Custom handler for displaying a dinosaur.
	 * @param dinosaurId the ID of the dinosaur to display
	 * @return a ModelAndView with the model attributes for the view
	 */
	@GetMapping("/{dinosaurId}")
	public ModelAndView showDinosaur(@PathVariable("dinosaurId") int dinosaurId) {
		ModelAndView mav = new ModelAndView("dinosaurs/dinosaurDetails");
		Optional<Dinosaur> optionalDinosaur = this.dinosaurs.findById(dinosaurId);
		Dinosaur dinosaur = optionalDinosaur.orElseThrow(() -> new IllegalArgumentException(
				"Dinosaur not found with id: " + dinosaurId + ". Please ensure the ID is correct "));
		mav.addObject(dinosaur);
		return mav;
	}

}
