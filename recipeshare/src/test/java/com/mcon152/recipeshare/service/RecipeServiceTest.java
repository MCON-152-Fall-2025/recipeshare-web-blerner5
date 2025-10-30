package com.mcon152.recipeshare.service;

import com.mcon152.recipeshare.Recipe;
import com.mcon152.recipeshare.repository.RecipeRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.mcon152.recipeshare.service.RecipeServiceImpl;

/**
 * Assignment: Implement all TODOs using Mockito features covered in class:
 *  - @Mock, @InjectMocks, @Captor, @ExtendWith(MockitoExtension.class)
 *  - Stubbing: thenReturn / thenAnswer / thenThrow
 *  - Verifications: verify(...), times/never/atLeast..., verifyNoMoreInteractions
 *  - InOrder (where meaningful)
 *  - Void stubbing: doNothing / doThrow (use deleteById for this)
 *  - Matchers: any(), eq(), argThat()
 *  - ArgumentCaptor
 *  - (Optional) Spy demo if you introduce a small helper in tests
 *
 * NOTE: This is a pure unit test. Do NOT start a Spring context.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("RecipeService (Mockito) — Assignment Skeleton")
class RecipeServiceTest {

    @Mock
    private RecipeRepository recipeRepository;

    @InjectMocks
    private RecipeServiceImpl recipeService; // CUT implements RecipeService

    @Captor
    private ArgumentCaptor<Recipe> recipeCaptor;

    // --- Helpers for sample data ---

    private Recipe newRecipeNoId() {
        return new Recipe(
                null,
                "Chocolate Cake",
                "Moist chocolate cake",
                "flour, eggs, cocoa",
                "mix, bake",
                8
        );
    }

    private Recipe savedRecipe(long id) {
        return new Recipe(
                id,
                "Chocolate Cake",
                "Moist chocolate cake",
                "flour, eggs, cocoa",
                "mix, bake",
                8
        );
    }

    // ------------------ addRecipe ------------------

    @Nested
    @DisplayName("addRecipe(Recipe)")
    class AddRecipe {

        @Test
        @DisplayName("returns saved entity (thenReturn) and calls repository.save once")
        void returnsSaved_andSavesOnce() {
            // TODO:
            // 1) when(recipeRepository.save(...)).thenReturn(savedRecipe(1L))
            // 2) call recipeService.addRecipe(newRecipeNoId())
            // 3) assert non-null id and fields
            // 4) verify(recipeRepository).save(any(Recipe.class)); verifyNoMoreInteractions(recipeRepository)

            //See code below as an example answer

            Recipe input = newRecipeNoId();
            Recipe saved = savedRecipe(1L);

            when(recipeRepository.save(any(Recipe.class))).thenReturn(saved);

            Recipe out = recipeService.addRecipe(input);
            assertEquals(1L, out.getId());
            assertEquals(saved, out);

            verify(recipeRepository).save(any(Recipe.class));
            verifyNoMoreInteractions(recipeRepository);
        }

        @Test
        @DisplayName("assigns ID dynamically (thenAnswer) and captures argument")
        void assignsId_thenAnswer_andCaptures() {
            // TODO:
            // 1) Use thenAnswer to return a new Recipe with id=1L, copying fields from arg
            // 2) capture the arg with ArgumentCaptor and assert title, id==null pre-save

            //See code below as an example answer

            when(recipeRepository.save(any(Recipe.class))).thenAnswer(inv -> {
                Recipe r = inv.getArgument(0);
                return new Recipe(1L, r.getTitle(), r.getDescription(),
                        r.getIngredients(), r.getInstructions(), r.getServings());
            });

            Recipe out = recipeService.addRecipe(newRecipeNoId());
            assertEquals(1L, out.getId());

            verify(recipeRepository).save(recipeCaptor.capture());
            Recipe sent = recipeCaptor.getValue();
            assertNull(sent.getId()); // before persistence
            assertEquals("Chocolate Cake", sent.getTitle());
        }

        @Test
        @DisplayName("propagates repository failure (thenThrow)")
        void propagatesRepositoryFailure() {
            when (recipeRepository.save(any(Recipe.class)))
                    .thenThrow(new IllegalStateException("DB down"));
                assertThrows(IllegalStateException.class, () -> {
                    recipeService.addRecipe(new Recipe());
            });
        }

        }
    }

    // ------------------ getAllRecipes ------------------

    @Nested
    @DisplayName("getAllRecipes()")
    class GetAllRecipes {

        @Test
        @DisplayName("returns list from repository")
        void returnsList() {
            List <Recipe> expected = List.of(savedRecipe(1));
            when(recipeRepository.findAll()).thenReturn(expected);

            List <Recipe> actual = recipeService.getAllRecipes();

            assertEquals(expected, actual);
            assertEquals(1,  actual.size());
            assertEquals(savedRecipe(1), actual.get(0));
            verify(recipeRepository).findAll();
            // TODO:
            // when(recipeRepository.findAll()).thenReturn(List.of(...))
            // assert same size/content; verify(findAll)

        }
    }

    // ------------------ getRecipeById ------------------

    @Nested
    @DisplayName("getRecipeById(long)")
    class GetById {

        @Test
        @DisplayName("returns Optional.present when found")
        void present() {
            when(recipeRepository.findById(1L)).thenReturn(Optional.of(savedRecipe(1L)));

            Optional <Recipe> result = recipeService.getRecipeById(1L);

            assertTrue(result.isPresent());
            assertEquals(savedRecipe(1L), result.get());
            verify(recipeRepository).findById(1L);
            // TODO: stub findById(1L)->Optional.of(savedRecipe(1L)), assert present

        }

        @Test
        @DisplayName("returns Optional.empty when missing")
        void empty() {
            when(recipeRepository.findById(1L)).thenReturn(Optional.empty());

            Optional <Recipe> result = recipeService.getRecipeById(1L);
            assertTrue(result.isEmpty());
            verify(recipeRepository).findById(1L);
            // TODO: stub Optional.empty, assert empty

        }
    }

    // ------------------ deleteRecipe ------------------

@Nested
@DisplayName("deleteRecipe(long)")
class DeleteRecipe {

    @Test
    @DisplayName("returns true when entity existed")
    void returnsTrue_whenExists() {
        long id = 1L;
        when(recipeRepository.existsById(id)).thenReturn(true);
        doNothing().when(recipeRepository).deleteById(id);

        boolean result = recipeService.deleteRecipe(id);
        assertTrue(result);

        InOrder inOrder = inOrder(recipeRepository);
        inOrder.verify(recipeRepository).existsById(id);
        inOrder.verify(recipeRepository).deleteById(id);
    }

    @Test
    @DisplayName("returns false when missing (never deletes)")
    void returnsFalse_whenMissing() {
        long id = 1L;
        when(recipeRepository.existsById(id)).thenReturn(false);

        boolean result = recipeService.deleteRecipe(id);
        assertFalse(result);

        verify(recipeRepository).existsById(id);
        verify(recipeRepository, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("propagates delete error (doThrow)")
    void propagatesDeleteError() {
        long id = 1L;
        when(recipeRepository.existsById(id)).thenReturn(true);
        doThrow(new RuntimeException("Delete Failed")).when(recipeRepository).deleteById(id);

        assertThrows(RuntimeException.class, () -> recipeService.deleteRecipe(id));
    }
}----------------- updateRecipe ------------------

    @Nested
    @DisplayName("updateRecipe(long, Recipe)")
    class UpdateRecipe {

        @Test
        @DisplayName("returns updated entity when exists")
        void returnsUpdated_whenExists() {
            long id = 1L;
            Recipe update = new Recipe(null, "Updated Title", "Updated Desc", "new Ingredients", "new steps", 4);
            Recipe updatedSaved = new Recipe(id, update.getTitle(), update.getDescription(), update.getIngredients(), update.getInstructions(), update.getServings());

            when(recipeRepository.findById(id)).thenReturn(Optional.empty());
            when(recipeRepository.save(any())).thenReturn(updatedSaved);

            Optional <Recipe> result = recipeService.updateRecipe(id, update);

            assertTrue(result.isPresent());
            assertEquals(updatedSaved, result.get());
            verify(recipeRepository).findById(id);
            verify(recipeRepository).save(any());

            // TODO:
            // findById -> present(existing)
            // save(...) -> updatedSaved
            // assert Optional.present & fields updated
            // capture arg and assert values
         }

        @Test
        @DisplayName("returns empty when entity missing")
        void returnsEmpty_whenMissing() {
            long id = 1L;
            when(recipeRepository.findById(id)).thenReturn(optional.empty());

            Optional <Recipe> result = recipeService.updateRecipe(id, newRecipeNoId());

            assertTrue(result.isEmpty());
            verify(recipeRepository).findById(id);
            verify(recipeRepository, never()).save(any());
            // TODO: findById -> empty; assert Optional.empty; verify save never called

        }
    }

    // ------------------ patchRecipe ------------------

    @Nested
    @DisplayName("patchRecipe(long, Recipe)")
    class PatchRecipe {

        @Test
        @DisplayName("applies only non-null fields (argThat)")
        void appliesNonNullFields_only() {
            long id = 1L;
            Recipe exisitng = savedRecipe(id);
            Recipe partialUpdate = new Recipe(null, "New Title", null, null, null, null);

            when(recipeRepository.findById(id)).thenReturn(Optional.of(exisitng));
            when(recipeRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

            Optional<Recipe> result = recipeService.patchRecipe(id, partialUpdate);

            assertTrue(result.isPresent());
            verify(recipeRepository).save(argThat(r -> r.getTitle().equals("New Title") && r.getDescription().equals(existing.getDescription())));

            // TODO:
            // findById -> present(existing)
            // provide partial with only title set
            // repository.save returns the modified entity (use thenAnswer echo)
            // verify save(argThat(...)) to ensure unchanged fields remain as-is
        }

        @Test
        @DisplayName("returns empty when entity missing")
        void returnsEmpty_whenMissing() {
            long id = 1L;
            when(recipeRepository.findById(id)).thenReturn(Optional.empty());

            Optional <Recipe> result = recipeService.patchRecipe(id, new Recipe());

            assertTrue(result.isEmpty());
            verify(recipeRepository).findById(id);
            verify(recipeRepository, never()).save(any());
            // TODO: findById -> empty; assert Optional.empty; verify save never called

         }
    }

    // ------------------ extra practice ------------------

    @Nested
    @DisplayName("Advanced stubbing & verification")
    class Advanced {

        @Test
        @DisplayName("consecutive stubs on existsById (true, false)")
        void consecutiveStubs_existsById() {
            long id = 1L;
            when(recipeRepository.existsById(id)).thenReturn(true, false);

            boolean  first = recipeService.deleteRecipe(id);
            boolean second = recipeService.deleteRecipe(id);

            assertTrue(first);
            assertFalse(second);

            verify(recipeRepository, times(2)).existsById(id);
            verify(recipeRepository, times(1)).deleteById(id);
            verifyNoMoreInteractions(recipeRepository);
            // TODO: when(existsById(1L)).thenReturn(true, false); verify two calls and no more

         }
    }

