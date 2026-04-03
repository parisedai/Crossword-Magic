package edu.jsu.mcis.cs408.crosswordmagic.view;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import java.util.ArrayList;
import java.util.List;

import com.google.android.material.tabs.TabLayoutMediator;

import edu.jsu.mcis.cs408.crosswordmagic.R;
import edu.jsu.mcis.cs408.crosswordmagic.databinding.TabContainerBinding;

public class TabLayoutContainer extends Fragment {

    private TabContainerBinding binding;
    private final List<Fragment> tabs = new ArrayList<>();

    public TabLayoutContainer() {
        super();
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        binding = TabContainerBinding.inflate(inflater, container, false);
        return binding.getRoot();

    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        tabs.clear();
        tabs.add(new PuzzleFragment(getString(R.string.tab_title_puzzle)));
        tabs.add(new ClueFragment(getString(R.string.tab_title_clues)));

        binding.pager.setAdapter(new TabsPagerAdapter(requireActivity(), tabs));

        new TabLayoutMediator(binding.tabLayout, binding.pager, (tab, position) -> {
            Fragment fragment = tabs.get(position);
            if (fragment instanceof TabFragment) {
                tab.setText(((TabFragment) fragment).getTabTitle());
            }
        }).attach();

    }

    private static class TabsPagerAdapter extends FragmentStateAdapter {

        private final List<Fragment> tabFragments;

        TabsPagerAdapter(@NonNull FragmentActivity activity, List<Fragment> tabFragments) {
            super(activity);
            this.tabFragments = tabFragments;
        }

        @NonNull
        @Override
        public Fragment createFragment(int position) {
            return tabFragments.get(position);
        }

        @Override
        public int getItemCount() {
            return tabFragments.size();
        }

    }

}
